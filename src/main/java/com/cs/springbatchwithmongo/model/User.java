package com.cs.springbatchwithmongo.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.annotation.Collation;

@Data
@Collation("user")
public class User {
    @Id
    private String id;
    private String firstName;
    private String lastName;
    private String city;
}
