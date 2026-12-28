package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.models.Profile;
import org.yearup.repository.ProfileRepository;

// Handles creating, getting, and updating the user profiles.
@Service
public class ProfileService
{
    private final ProfileRepository profileRepository;

    // Constructor injection to the profile repository.
    public ProfileService(ProfileRepository profileRepository)
    {
        this.profileRepository = profileRepository;
    }

    // Creates and saves a new user profile in the database.
    public Profile create(Profile profile)
    {
        return profileRepository.save(profile);
    }

    // Gets a user's profile by their user id.
    // Returns null if the profile does not exist.
    public Profile getByUserId(int userId) {

        return profileRepository.findById(userId).orElse(null);
    }

    // Updates an existing user's profile.
    public Profile update(int userId, Profile profile) {

        // Gets the existing profile from the database.
        Profile exist = profileRepository.findById(userId).orElse(null);

        // Return null if the user's profile does not exist.
        if (exist == null) {
            return null;
        }

        // Update the user information while keeping the original id.
        exist.setFirstName(profile.getFirstName());
        exist.setLastName(profile.getLastName());
        exist.setPhone(profile.getPhone());
        exist.setEmail(profile.getEmail());
        exist.setAddress(profile.getAddress());
        exist.setCity(profile.getCity());
        exist.setState(profile.getState());
        exist.setZip(profile.getZip());

        // Save the changes and return the updated profile.
        return profileRepository.save(exist);
    }
}
