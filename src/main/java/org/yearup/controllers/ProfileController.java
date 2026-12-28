package org.yearup.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.Profile;
import org.yearup.models.User;
import org.yearup.service.ProfileService;
import org.yearup.service.UserService;
import java.security.Principal;

// Handles HTTP requests for getting and updating user profiles.
// @RestController allows the controller to return data as JSON.
// @RequestMapping sets the URL to /profile.
// @CrossOrigin allows the frontend to communicate with the API.
// All endpoints require the user to be authenticated.
@RestController
@RequestMapping("/profile")
@CrossOrigin
@PreAuthorize("isAuthenticated()")
public class ProfileController {

    private final ProfileService profileService;
    private final UserService userService;

    // Constructor injection to the profile and user services.
    public ProfileController(ProfileService profileService, UserService userService) {
        this.profileService = profileService;
        this.userService = userService;
    }

    // GET /profile - Returns the current logged in user's profile.
    @GetMapping
    public Profile getProfile(Principal principal) {

        // Gets the authenticated username from the Principal object.
        String userName = principal.getName();

        // Find the user in the database and get their id.
        User user = userService.getByUserName(userName);
        int userId = user.getId();

        // Gets the user's profile from the service layer.
        Profile profile = profileService.getByUserId(userId);

        // Return 404 if the user's profile does not exist.
        if (profile == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found for user with id " + userId);
        }

        // Return the user's profile with 200 ok.
        return profile;
    }

    // PUT /profile - Updates the current logged in user's profile.
    @PutMapping
    public Profile updateProfile(Principal principal, @RequestBody Profile profile) {

        // Gets the authenticated username from the Principal object.
        String userName = principal.getName();

        // Find the user in the database and get their id.
        User user = userService.getByUserName(userName);
        int userId = user.getId();

        // Update the user's profile using the information from the request body.
        Profile updated = profileService.update(userId, profile);

        // Return 404 if the user's profile does not exist.
        if (updated == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found for user with id " + userId);
        }

        // Return the updated profile with 200 ok.
        return updated;
    }
}
