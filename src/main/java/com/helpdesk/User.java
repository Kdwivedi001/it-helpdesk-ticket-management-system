package com.helpdesk;
import java.io.Serializable;
public record User(long id, String email, String role) implements Serializable {
    public boolean admin(){return "ADMIN".equals(role);}
}
