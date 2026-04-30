package techgroup.techartifcat.security;

import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import techgroup.techartifcat.entity.UserEntity;
import techgroup.techartifcat.repository.UserRepository;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(@NonNull String userName) throws UsernameNotFoundException {
        UserEntity userEntityResponse = userRepository.findByUsername(userName)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + userName));

        return org.springframework.security.core.userdetails.User.builder()
                .username(userEntityResponse.getUsername())
                .password(userEntityResponse.getPassword())
                //.roles(userEntityResponse.getRoles().toArray(new String[0]))
                .build();
    }
}
