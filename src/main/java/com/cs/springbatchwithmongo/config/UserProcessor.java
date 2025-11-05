package com.cs.springbatchwithmongo.config;

import com.cs.springbatchwithmongo.model.User;
import com.mongodb.lang.NonNull;
import org.springframework.batch.item.ItemProcessor;

public class UserProcessor implements ItemProcessor<User,User> {
    @Override
    public User process(@NonNull User item)  {
        return item;
    }
}
