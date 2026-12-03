package es.ugr.dss.dssshop.model;

import java.util.List;


public class UserInfo {
    private String username;
    private List<String> roles;
    private boolean admin;

    public String getUsername() { return username; }
    public List<String> getRoles() { return roles; }
    public boolean isAdmin() { return admin; }
}