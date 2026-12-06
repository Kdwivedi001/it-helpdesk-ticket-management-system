package com.helpdesk;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class SecurityTest {
    @Test void escapesMarkup(){assertEquals("&lt;script&gt;&amp;&quot;&#39;",Security.html("<script>&\"'"));}
    @Test void rejectsEmpty(){assertThrows(IllegalArgumentException.class,()->Security.validate("  ",10));}
    @Test void rejectsLong(){assertThrows(IllegalArgumentException.class,()->Security.validate("abc",2));}
    @Test void validatesRoles(){assertTrue(new User(1,"a@example.com","ADMIN").admin());assertFalse(new User(2,"b@example.com","EMPLOYEE").admin());}
}
