package authservice.service;

import lombok.AllArgsConstructor;
import lombok.Data;
import authservice.entities.UserInfo;
import authservice.eventProducer.UserInfoProducer;
import authservice.model.UserInfoDto;
import authservice.repository.UserInfoRepository;
import authservice.util.ValidationUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@AllArgsConstructor
@Data
public class UserDetailServiceImpl implements UserDetailsService {

    @Autowired
    private final UserInfoRepository userRepository;

    @Autowired
    private final PasswordEncoder passwordEncoder;

    @Autowired
    private final UserInfoProducer userInfoProducer;

//    public UserDetailServiceImpl(UserInfoRepository userRepository, PasswordEncoder passwordEncoder) {
//    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserInfo user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));
        return new CustomUserDetails(user);
    }

    public UserInfo ifUserExists(UserInfoDto userInfoDto) {
        return userRepository.findByUsername(userInfoDto.getUsername()).orElse(null);
    }

    public boolean signupUser(UserInfoDto userInfoDto) {
        ValidationUtil.validateUser(userInfoDto);
        if (ifUserExists(userInfoDto) != null) {
            return false;
        }
        String userId = UUID.randomUUID().toString();

        UserInfo userInfo = new UserInfo();
        userInfo.setUserId(userId);
        userInfo.setUsername(userInfoDto.getUsername());
        userInfo.setPassword(passwordEncoder.encode(userInfoDto.getPassword()));
        userRepository.save(userInfo);

        userInfoDto.setUserId(userId);
        userInfoProducer.sendEventToKafka(userInfoDto);

        return true;
    }
}
