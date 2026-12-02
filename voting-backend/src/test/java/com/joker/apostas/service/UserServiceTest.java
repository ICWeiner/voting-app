package com.joker.apostas.service;

import com.joker.apostas.dto.SignUpDto;
import com.joker.apostas.dto.UserDto;
import com.joker.apostas.exception.AppException;
import com.joker.apostas.mapper.UserMapper;
import com.joker.apostas.model.User;
import com.joker.apostas.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.nio.CharBuffer;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserService userService;

    private SignUpDto signUpDto;

    @BeforeEach
    void setUp() {
        signUpDto = SignUpDto.builder()
                .username("diogo")
                .email("diogo@example.com")
                .password("secret123".toCharArray())
                // a malicious client can no longer even submit a role field
                .build();
    }

    @Test
    void registerAlwaysCreatesPlainUsersRegardlessOfPayloadRole() {
        when(userRepository.findByUsername("diogo")).thenReturn(Optional.empty());
        when(userRepository.findByEmail("diogo@example.com")).thenReturn(Optional.empty());
        when(userMapper.signUpToUser(signUpDto)).thenReturn(User.builder()
                .username("diogo").email("diogo@example.com").role("ADMIN").build());
        when(passwordEncoder.encode(any())).thenReturn("hashed");
        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(userMapper.toUserDto(any(User.class))).thenReturn(UserDto.builder().build());

        userService.register(signUpDto);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        org.mockito.Mockito.verify(userRepository).save(captor.capture());
        User saved = captor.getValue();
        assertThat(saved.getRole()).isEqualTo("USER"); // payload role ignored
        assertThat(saved.getPassword()).isEqualTo("hashed");
    }

    @Test
    void registerRejectsDuplicateUsername() {
        when(userRepository.findByUsername("diogo"))
                .thenReturn(Optional.of(User.builder().build()));

        assertThatThrownBy(() -> userService.register(signUpDto))
                .isInstanceOf(AppException.class)
                .hasMessageContaining("already exists")
                .extracting("status")
                .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void registerRejectsDuplicateEmail() {
        when(userRepository.findByUsername("diogo")).thenReturn(Optional.empty());
        when(userRepository.findByEmail("diogo@example.com"))
                .thenReturn(Optional.of(User.builder().build()));

        assertThatThrownBy(() -> userService.register(signUpDto))
                .isInstanceOf(AppException.class)
                .hasMessageContaining("Email already in use")
                .extracting("status")
                .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void loginRejectsWrongPassword() {
        com.joker.apostas.dto.CredentialsDto credentials =
                new com.joker.apostas.dto.CredentialsDto("diogo", "wrongpass".toCharArray());
        User user = User.builder().username("diogo")
                .password("hashed").role("USER").build();
        when(userRepository.findByUsername("diogo")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(CharBuffer.wrap("wrongpass".toCharArray()), "hashed"))
                .thenReturn(false);

        assertThatThrownBy(() -> userService.login(credentials))
                .isInstanceOf(AppException.class)
                .hasMessage("Invalid password");
    }
}
