package br.edu.ufersa.masterSkewb.features.auth;

import br.edu.ufersa.masterSkewb.features.auth.dtos.UserResponse;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Service
class UserDetailImpl implements UserDetailServiceExtend {
    private final UserRepository userRepository;

    public UserDetailImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByEmailEmail(username).orElseThrow(
                () -> new UsernameNotFoundException("Usuário não encontrado" + username)
        );
    }

    @Override
    public UserResponse loadUserById(long id) {
        User user = userRepository.findById(id).orElseThrow(
                () -> new UsernameNotFoundException("Usuário não encontrado" + id)
        );
        return new UserResponse(user.getId(), user.getName(), user.getEmail());
    }

    @Override
    public Map<Long, UserResponse> loadUsersByIds(List<Long> ids) {
        Map<Long, UserResponse> usersById = new HashMap<>();
        userRepository.findAllById(ids).forEach(user ->
                usersById.put(user.getId(), new UserResponse(user.getId(), user.getName(), user.getEmail()))
        );

        for (Long id : ids) {
            if (!usersById.containsKey(id)) {
                throw new UsernameNotFoundException("Usuário não encontrado" + id);
            }
        }

        return usersById;
    }
}
