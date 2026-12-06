package com.helpdesk;
import java.util.Set;
public final class Security {
    public static final Set<String> PRIORITIES=Set.of("LOW","MEDIUM","HIGH","CRITICAL");
    public static final Set<String> STATUSES=Set.of("OPEN","IN_PROGRESS","RESOLVED","CLOSED");
    public static String html(Object value){return value==null?"":value.toString().replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;").replace("'","&#39;");}
    static String validate(String value,int max){if(value==null||value.isBlank()||value.length()>max)throw new IllegalArgumentException("Invalid input");return value.strip();}
}
