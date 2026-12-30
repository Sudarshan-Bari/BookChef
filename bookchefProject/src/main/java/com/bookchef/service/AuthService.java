package com.bookchef.service;

import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.bookchef.dto.AuthResponse;
import com.bookchef.dto.ChefRegisterRequest;
import com.bookchef.dto.CustomerRegisterRequest;
import com.bookchef.dto.LoginRequest;
import com.bookchef.entity.ChefProfile;
import com.bookchef.entity.Cuisine;
import com.bookchef.entity.User;
import com.bookchef.enums.UserRole;
import com.bookchef.repository.ChefProfileRepository;
import com.bookchef.repository.CuisineRepository;
import com.bookchef.repository.UserRepository;
import com.bookchef.security.JwtService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final ChefProfileRepository chefProfileRepository;
    private final CuisineRepository cuisineRepository;

    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    // CUSTOMER REGISTRATION

    @Transactional
    public AuthResponse registerCustomer(
            CustomerRegisterRequest request) {

        validateDuplicateUser(
                request.getEmail(),
                request.getPhone());

        User user = new User();

        user.setName(request.getName().trim());
        user.setEmail(request.getEmail().trim().toLowerCase());
        user.setPhone(request.getPhone());
        user.setPassword(
                passwordEncoder.encode(request.getPassword()));

        user.setRole(UserRole.CUSTOMER);

        User savedUser = userRepository.save(user);

        return buildResponse(savedUser, null);
    }

    // CHEF REGISTRATION

    @Transactional
    public AuthResponse registerChef(ChefRegisterRequest request) {

        validateDuplicateUser(
                request.getEmail(),
                request.getPhone());

        Set<Long> cuisineIds = request.getCuisineIds();

        List<Cuisine> cuisines =
                cuisineRepository.findAllById(cuisineIds);

        if (cuisines.size() != cuisineIds.size()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "One or more cuisine IDs are invalid");
        }

        User user = new User();

        user.setName(request.getName().trim());
        user.setEmail(request.getEmail().trim().toLowerCase());
        user.setPhone(request.getPhone());
        user.setPassword(
                passwordEncoder.encode(request.getPassword()));

        user.setRole(UserRole.CHEF);

        User savedUser = userRepository.save(user);

        ChefProfile chef = new ChefProfile();

        chef.setUser(savedUser);
        chef.setExperience(request.getExperience());
        chef.setDescription(request.getDescription());
        chef.setHourlyRate(request.getHourlyRate());

        chef.setProfileImageUrl(request.getProfileImageUrl());

        chef.setCountry(request.getCountry());
        chef.setState(request.getState());
        chef.setCity(request.getCity());
        chef.setArea(request.getArea());
        chef.setPincode(request.getPincode());

        chef.setServiceRadius(request.getServiceRadius());

        chef.setCuisines(Set.copyOf(cuisines));

        // Chef approval starts as PENDING.
        // Razorpay linked account starts as NOT_STARTED.

        ChefProfile savedChef =
                chefProfileRepository.save(chef);

        return buildResponse(savedUser, savedChef);
    }

    // LOGIN

    public AuthResponse login(LoginRequest request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail().trim().toLowerCase(),
                        request.getPassword()
                )
        );

        User user = userRepository.findByEmail(
                request.getEmail().trim().toLowerCase()
        ).orElseThrow(() ->
                new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid email or password"));

        ChefProfile chef = null;

        if (user.getRole() == UserRole.CHEF) {

            chef = chefProfileRepository.findByUserId(user.getId())
                    .stream()
                    .findFirst()
                    .orElseThrow(() ->
                        new ResponseStatusException(
                            HttpStatus.INTERNAL_SERVER_ERROR,
                            "Chef profile not found"));
        }

        return buildResponse(user, chef);
    }

    // DUPLICATE VALIDATION

    private void validateDuplicateUser(
            String email,
            String phone) {

        if (userRepository.existsByEmail(
                email.trim().toLowerCase())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email is already registered");
        }

        if (userRepository.existsByPhone(phone)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Phone number is already registered");
        }
    }

    // COMMON AUTH RESPONSE

    private AuthResponse buildResponse(
            User user,
            ChefProfile chef) {

        String token = jwtService.generateToken(user);

        String chefStatus = chef == null
                ? null
                : chef.getApprovalStatus().name();

        return new AuthResponse(
                token,
                "Bearer",
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole().name(),
                chefStatus
        );
    }
}