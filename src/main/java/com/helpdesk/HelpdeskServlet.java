package com.helpdesk;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;
import java.sql.SQLException;
import java.util.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
@WebServlet(value="/app/*",loadOnStartup=1)
public class HelpdeskServlet extends HttpServlet {
    private final Repository repo=new Repository();
    @Override public void init() throws ServletException {
        try {Class.forName("com.mysql.cj.jdbc.Driver"); for(String role:List.of("ADMIN","EMPLOYEE")){String email=System.getenv(role+"_EMAIL"), password=System.getenv(role+"_PASSWORD");if(email!=null && password!=null)repo.provision(email,password,role);}}
        catch(Exception e){throw new ServletException("Database initialization failed",e);}
    }
    private String path(HttpServletRequest r){return r.getPathInfo()==null?"/":r.getPathInfo();}
    private void redirect(HttpServletRequest r,HttpServletResponse s,String path)throws IOException{s.sendRedirect(r.getContextPath()+"/app"+path);}
    private User user(HttpServletRequest r){return (User)r.getSession().getAttribute("user");}
    private void headers(HttpServletResponse s){s.setHeader("Cache-Control","no-store");s.setHeader("X-Content-Type-Options","nosniff");s.setHeader("X-Frame-Options","DENY");s.setHeader("Content-Security-Policy","default-src 'self'; frame-ancestors 'none'; base-uri 'self'; form-action 'self'");}
    @Override protected void doGet(HttpServletRequest r,HttpServletResponse s)throws IOException,ServletException{
        headers(s);var session=r.getSession();if(session.getAttribute("csrf")==null)session.setAttribute("csrf",UUID.randomUUID().toString());
        User u=user(r);if(u==null){r.getRequestDispatcher("/WEB-INF/login.jsp").forward(r,s);return;}
        try {if(path(r).equals("/report")){if(!u.admin()){s.sendError(403);return;}report(s,repo.tickets(u));return;}
            if(!Set.of("/","/login").contains(path(r))){s.sendError(404);return;}
            r.setAttribute("tickets",repo.tickets(u));if(u.admin())r.setAttribute("admins",repo.admins());r.getRequestDispatcher("/WEB-INF/dashboard.jsp").forward(r,s);
        }catch(SQLException e){log("Database operation failed",e);s.sendError(500);}
    }
    @Override protected void doPost(HttpServletRequest r,HttpServletResponse s)throws IOException,ServletException{
        headers(s);r.setCharacterEncoding("UTF-8");var session=r.getSession();Object csrf=session.getAttribute("csrf");if(csrf==null||!csrf.equals(r.getParameter("csrf"))){s.sendError(403);return;}
        try {String p=path(r);if(p.equals("/login")){String email=Security.validate(r.getParameter("email"),254),password=Security.validate(r.getParameter("password"),72); // preserve password whitespace
                password=r.getParameter("password");if(password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length>72)throw new IllegalArgumentException();User u=repo.authenticate(email,password);if(u==null){r.setAttribute("error","Invalid email or password.");r.getRequestDispatcher("/WEB-INF/login.jsp").forward(r,s);return;}r.changeSessionId();session.setAttribute("user",u);session.setAttribute("csrf",UUID.randomUUID().toString());redirect(r,s,"/");return;}
            User u=user(r);if(u==null){s.sendError(401);return;}if(p.equals("/logout")){session.invalidate();redirect(r,s,"/login");return;}
            String priority=r.getParameter("priority");if(!Security.PRIORITIES.contains(priority))throw new IllegalArgumentException();
            if(p.equals("/create")){if(u.admin()){s.sendError(403);return;}repo.create(u,Security.validate(r.getParameter("title"),150),Security.validate(r.getParameter("description"),5000),priority);}
            else if(p.equals("/update")){if(!u.admin()){s.sendError(403);return;}String status=r.getParameter("status"),a=r.getParameter("assignee");if(!Security.STATUSES.contains(status)||a==null)throw new IllegalArgumentException();if(!repo.update(Long.parseLong(r.getParameter("id")),status,priority,a.isBlank()?null:Long.valueOf(a))){s.sendError(404);return;}}
            else{s.sendError(404);return;}redirect(r,s,"/");
        }catch(IllegalArgumentException|NullPointerException e){s.sendError(400,"Invalid request");}catch(SQLException e){log("Database operation failed",e);s.sendError(500);}
    }
    private void report(HttpServletResponse s,List<Ticket> tickets)throws IOException{
        try(var book=new XSSFWorkbook()){var sheet=book.createSheet("Tickets");String[] headings={"ID","Title","Description","Priority","Status","Employee","Assigned to","Created","Updated"};var row=sheet.createRow(0);var style=book.createCellStyle();var font=book.createFont();font.setBold(true);style.setFont(font);for(int i=0;i<headings.length;i++){var cell=row.createCell(i);cell.setCellValue(headings[i]);cell.setCellStyle(style);sheet.setColumnWidth(i,(i==2?55:24)*256);}int n=1;for(var t:tickets){row=sheet.createRow(n++);row.createCell(0).setCellValue(Long.toString(t.id()));String[] v={t.title(),t.description(),t.priority(),t.status(),t.owner(),t.assignee(),t.created(),t.updated()};for(int i=0;i<v.length;i++)row.createCell(i+1).setCellValue(v[i]==null?"":v[i]);}sheet.createFreezePane(0,1);sheet.setAutoFilter(new org.apache.poi.ss.util.CellRangeAddress(0,Math.max(0,n-1),0,8));var summary=book.createSheet("Summary");int j=0;for(String status:List.of("OPEN","IN_PROGRESS","RESOLVED","CLOSED")){var rr=summary.createRow(j++);rr.createCell(0).setCellValue(status);rr.createCell(1).setCellValue(tickets.stream().filter(t->t.status().equals(status)).count());}summary.setColumnWidth(0,22*256);s.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");s.setHeader("Content-Disposition","attachment; filename=helpdesk-report.xlsx");book.write(s.getOutputStream());}
    }
}
