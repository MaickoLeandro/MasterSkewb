package br.edu.ufersa.masterSkewb.features.auth;

import br.edu.ufersa.masterSkewb.features.auth.dtos.UserResponse;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.List;
import java.util.Map;

public interface UserDetailServiceExtend extends UserDetailsService {
    UserResponse loadUserById(long id);
    Map<Long, UserResponse> loadUsersByIds(List<Long> ids);
}
