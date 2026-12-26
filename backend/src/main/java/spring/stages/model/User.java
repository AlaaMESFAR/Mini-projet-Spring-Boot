package spring.stages.model;

import java.util.ArrayList;
import java.util.Collection;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
// "user" is a reserved word in some databases
@Table(name = "users")
public class User {

    @Id
    @NotBlank
    @Size(max = 50)
    private String username;

    private String password;

    private boolean actived;

    @ManyToMany
    @JoinTable(name = "USERS_ROLES")
    private Collection<Role> roles = new ArrayList<Role>();

    public User() {
    }

    public User(String username, String password, boolean actived, Collection<Role> roles) {
        this.username = username;
        this.password = password;
        this.actived = actived;
        this.roles = roles;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean isActived() {
        return actived;
    }

    public void setActived(boolean actived) {
        this.actived = actived;
    }

    public Collection<Role> getRoles() {
        return roles;
    }

    public void setRoles(Collection<Role> roles) {
        this.roles = roles;
    }
}
