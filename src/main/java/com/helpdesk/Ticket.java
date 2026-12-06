package com.helpdesk;
public record Ticket(long id,String title,String description,String priority,String status,String owner,String assignee,String created,String updated) {}
