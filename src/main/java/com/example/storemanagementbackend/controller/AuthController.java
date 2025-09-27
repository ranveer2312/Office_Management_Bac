package com.example.storemanagementbackend.controller;

import com.example.storemanagementbackend.dto.AuthRequest;
import com.example.storemanagementbackend.dto.AuthResponse;
import com.example.storemanagementbackend.dto.RegisterRequest;
import com.example.storemanagementbackend.model.Employee;
import com.example.storemanagementbackend.repository.EmployeeRepository;
import com.example.storemanagementbackend.repository.UserRepository;
import com.example.storemanagementbackend.service.AuthService;
import com.example.storemanagementbackend.service.JwtService;
import com.example.storemanagementbackend.service.EmailService;
import com.example.storemanagementbackend.entity.User;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = {
        "https://idmstiranga.online",
        "http://idmstiranga.online",
        "http://localhost:3000"
})
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final EmailService emailService;

    // Temporary in-memory OTP store (replace with DB/Redis in production)
    private final Map<String, String> otpStore = new HashMap<>();

    /** ================= REGISTER ================= */
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    /** ================= LOGIN ================= */
    @PostMapping("/login")
    public ResponseEntity<?> unifiedLogin(@RequestBody AuthRequest request) {
        // Try User
        User user = userRepository.findByEmail(request.getEmail()).orElse(null);
        if (user != null && passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return ResponseEntity.ok(buildUserResponse(user));
        }
        // Try Employee
        Employee employee = employeeRepository.findByEmail(request.getEmail()).orElse(null);
        if (employee != null && passwordEncoder.matches(request.getPassword(), employee.getPassword())) {
            return ResponseEntity.ok(buildEmployeeResponse(employee));
        }
        return ResponseEntity.status(401).body("Invalid email or password");
    }

    /** ================= FORGOT PASSWORD ================= */
    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody Map<String, String> body) {
        String email = body.get("email");

        // Generate and save OTP
        String otp = String.format("%06d", new Random().nextInt(999999));
        otpStore.put(email, otp);

        // Send OTP email
        emailService.sendOtpEmail(email, otp);

        return ResponseEntity.ok(Map.of(
                "message", "OTP sent to email",
                "timestamp", LocalDateTime.now().toString()));
    }

    /** ================= RESET PASSWORD ================= */
    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        String otp = body.get("otp");
        String newPassword = body.get("newPassword");

        // Validate OTP
        if (!otpStore.containsKey(email) || !otpStore.get(email).equals(otp)) {
            return ResponseEntity.badRequest().body("Invalid or expired OTP");
        }

        // Reset password for User
        User user = userRepository.findByEmail(email).orElse(null);
        if (user != null) {
            user.setPassword(passwordEncoder.encode(newPassword));
            userRepository.save(user);
            otpStore.remove(email);
            return ResponseEntity.ok("Password reset successful for user.");
        }

        // Reset password for Employee
        Employee employee = employeeRepository.findByEmail(email).orElse(null);
        if (employee != null) {
            employee.setPassword(passwordEncoder.encode(newPassword));
            employeeRepository.save(employee);
            otpStore.remove(email);
            return ResponseEntity.ok("Password reset successful for employee.");
        }

        return ResponseEntity.status(404).body("Email not found");
    }

    /** ================= CURRENT USER ================= */
    @GetMapping("/current-user")
    public ResponseEntity<?> getCurrentUser(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(401).body("No token provided");
        }

        String token = authHeader.substring(7);
        String email = jwtService.extractUsername(token);

        if (email == null)
            return ResponseEntity.status(401).body("Invalid token");

        User user = userRepository.findByEmail(email).orElse(null);
        if (user != null)
            return ResponseEntity.ok(buildUserResponse(user));

        Employee employee = employeeRepository.findByEmail(email).orElse(null);
        if (employee != null)
            return ResponseEntity.ok(buildEmployeeResponse(employee));

        return ResponseEntity.status(404).body("User not found");
    }

    /** ================= HELPER METHODS ================= */
    private AuthResponse buildUserResponse(User user) {
        String token = jwtService.generateToken(user);
        AuthResponse response = new AuthResponse();
        response.setEmail(user.getEmail());
        response.setRoles(user.getRoles().stream().map(r -> r.getName()).toList());
        response.setToken(token);
        return response;
    }

    private AuthResponse buildEmployeeResponse(Employee employee) {
        String token = jwtService.generateToken(employee);
        AuthResponse response = new AuthResponse();
        response.setEmployeeId(employee.getEmployeeId());
        response.setEmployeeName(employee.getEmployeeName());
        response.setEmail(employee.getEmail());
        response.setDepartment(employee.getDepartment());
        response.setPosition(employee.getPosition());
        response.setStatus(employee.getStatus());
        response.setRoles(List.of("EMPLOYEE"));
        response.setToken(token);
        return response;
    }
}
