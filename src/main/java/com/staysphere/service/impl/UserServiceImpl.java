package com.staysphere.service.impl;
import java.util.Locale;
import com.staysphere.dto.RegisterRequest;
import com.staysphere.entity.User;
import com.staysphere.enums.Role;
import com.staysphere.exception.ResourceAlreadyExistsException;
import com.staysphere.exception.ResourceNotFoundException;
import com.staysphere.repository.UserRepository;
import com.staysphere.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public User registerUser(RegisterRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);

        // 5. Duplicate email check -> ResourceAlreadyExistsException
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new ResourceAlreadyExistsException("Email is already registered: " + normalizedEmail);
        }

        User user = new User();
        user.setFullName(request.fullName().trim());
        user.setEmail(normalizedEmail);

        // 2 & 3. Raw password encode karke User entity mein set
        String encodedPassword = passwordEncoder.encode(request.password());
        user.setPassword(encodedPassword);

        user.setPhoneNumber(request.phoneNumber() != null ? request.phoneNumber().trim() : null);

        // 4. Default role CUSTOMER + active account status
        user.setRole(Role.CUSTOMER);
        user.setEnabled(true);

        // 6. Save & return persisted User
        return userRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public User getUserByEmail(String email) {
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        return userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + normalizedEmail));
    }
}