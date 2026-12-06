package com.helpdesk;
import java.sql.*;
import java.util.*;
import org.mindrot.jbcrypt.BCrypt;
final class Repository {
    User authenticate(String email,String password) throws SQLException {
        try(var c=Database.connect();var p=c.prepareStatement("SELECT id,email,role,password_hash FROM users WHERE email=?")){
            p.setString(1,email);try(var r=p.executeQuery()){if(r.next() && BCrypt.checkpw(password,r.getString("password_hash"))) return new User(r.getLong("id"),r.getString("email"),r.getString("role"));}return null;
        }
    }
    void provision(String email,String password,String role) throws SQLException {
        if(password.length()<12 || password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length>72) throw new IllegalArgumentException("Password must be 12 characters minimum and at most 72 UTF-8 bytes");
        try(var c=Database.connect();var p=c.prepareStatement("INSERT INTO users(email,password_hash,role) VALUES(?,?,?) ON DUPLICATE KEY UPDATE id=id")){
            p.setString(1,email);p.setString(2,BCrypt.hashpw(password,BCrypt.gensalt(12)));p.setString(3,role);p.executeUpdate();
        }
    }
    List<Ticket> tickets(User user) throws SQLException {
        String sql="SELECT t.*,u.email owner,a.email assignee FROM tickets t JOIN users u ON u.id=t.employee_id LEFT JOIN users a ON a.id=t.assigned_to"+(user.admin()?"":" WHERE t.employee_id=?")+" ORDER BY t.created_at DESC,t.id DESC";
        try(var c=Database.connect();var p=c.prepareStatement(sql)){
            if(!user.admin())p.setLong(1,user.id());try(var r=p.executeQuery()){var out=new ArrayList<Ticket>();while(r.next())out.add(new Ticket(r.getLong("id"),r.getString("title"),r.getString("description"),r.getString("priority"),r.getString("status"),r.getString("owner"),r.getString("assignee"),r.getString("created_at"),r.getString("updated_at")));return out;}
        }
    }
    void create(User user,String title,String description,String priority) throws SQLException {
        try(var c=Database.connect();var p=c.prepareStatement("INSERT INTO tickets(employee_id,title,description,priority) VALUES(?,?,?,?)")){p.setLong(1,user.id());p.setString(2,title);p.setString(3,description);p.setString(4,priority);p.executeUpdate();}
    }
    List<User> admins() throws SQLException {
        try(var c=Database.connect();var p=c.prepareStatement("SELECT id,email,role FROM users WHERE role='ADMIN' ORDER BY email");var r=p.executeQuery()){var out=new ArrayList<User>();while(r.next())out.add(new User(r.getLong(1),r.getString(2),r.getString(3)));return out;}
    }
    boolean update(long id,String status,String priority,Long assignee) throws SQLException {
        try(var c=Database.connect();var p=c.prepareStatement("UPDATE tickets SET status=?,priority=?,assigned_to=? WHERE id=? AND (? IS NULL OR EXISTS(SELECT 1 FROM users WHERE id=? AND role='ADMIN'))")){
            p.setString(1,status);p.setString(2,priority);p.setObject(3,assignee,Types.BIGINT);p.setLong(4,id);p.setObject(5,assignee,Types.BIGINT);p.setObject(6,assignee,Types.BIGINT);return p.executeUpdate()>0;
        }
    }
}
