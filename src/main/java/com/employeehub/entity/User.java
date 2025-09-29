package com.employeehub.entity;

import java.util.Set;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.*;
import jakarta.persistence.JoinColumn;



@Entity
@Getter 
@Setter 
@NoArgsConstructor 
@AllArgsConstructor
@Table(name = "users",catalog = "employee_hub")
public class User {
	@Id
    @GeneratedValue
    private UUID id;
	@Column(unique = true, nullable = false)
    private String email;
	private String password;
	private String fullName;
	private boolean enabled = true;
	
	 @ManyToMany(fetch = FetchType.EAGER)
	    @JoinTable(
	    	catalog = "employee_hub",
	        name = "user_roles",
	        joinColumns = @JoinColumn(name = "user_id"),
	        inverseJoinColumns = @JoinColumn(name = "role_id")
	    )
	    private Set<Role> roles;
}
