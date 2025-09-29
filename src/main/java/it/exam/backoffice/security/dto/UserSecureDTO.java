package it.exam.backoffice.security.dto;

import it.exam.backoffice.user.entity.UserEntity;
import it.exam.backoffice.user.entity.UserRoleEntity;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.ArrayList;
import java.util.List;

@Getter
public class UserSecureDTO extends User{

    private static final String ROLE_PREFIX = "ROLE_";

    private String userId;
    private String userName;
    
    public UserSecureDTO(UserEntity entity) {
        super(entity.getUserId(), entity.getPasswd(), makeGrantedAuthorities(entity.getRole()));

        this.userId = entity.getUserId();
        this.userName = entity.getUserName();
    }

    private static  List<GrantedAuthority> makeGrantedAuthorities(UserRoleEntity entity) {
        List<GrantedAuthority> list = new ArrayList<>();

        list.add(new SimpleGrantedAuthority(ROLE_PREFIX + entity.getRoleId()));
        return list;
    }
}
