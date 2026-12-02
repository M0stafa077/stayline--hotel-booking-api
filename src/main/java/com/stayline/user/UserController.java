package com.stayline.user;

import com.stayline.api.ApiResponse;
import com.stayline.api.Sorting;
import com.stayline.api.exception.ResourceNotFoundException;
import com.stayline.security.AuthenticatedUser;
import com.stayline.security.annotations.AdminOnly;
import com.stayline.security.annotations.Authenticated;
import com.stayline.security.annotations.CurrentUser;
import com.stayline.user.dtos.UserDto;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserController {

    private static final Set<String> SORTABLE = Set.of("email", "firstName", "lastName", "role", "createdAt");

    private final UserRepository users;

    @GetMapping("/me")
    @Authenticated
    public ApiResponse<UserDto> me(@CurrentUser AuthenticatedUser currentUser) {
        return users.findById(currentUser.id())
                .map(UserDto::of)
                .map(ApiResponse::ok)
                .orElseThrow(() -> new ResourceNotFoundException("user"));
    }

    @GetMapping
    @AdminOnly
    public ApiResponse<List<UserDto>> list(Pageable pageable) {
        Sorting.requireAllowed(pageable, SORTABLE);
        return ApiResponse.page(users.findAll(pageable).map(UserDto::of));
    }
}
