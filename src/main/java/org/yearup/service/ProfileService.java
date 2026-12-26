package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.models.Profile;
import org.yearup.repository.ProfileRepository;

@Service
public class ProfileService
{
    private final ProfileRepository profileRepository;

    public ProfileService(ProfileRepository profileRepository)
    {
        this.profileRepository = profileRepository;
    }

    public Profile create(Profile profile)
    {
        return profileRepository.save(profile);
    }

    public Profile getByUserId(int userId) {

        return profileRepository.findById(userId).orElse(null);
    }

    public Profile update(int userId, Profile profile) {

        Profile exist = profileRepository.findById(userId).orElse(null);
        if (exist == null) {
            return null;
        }

        exist.setFirstName(profile.getFirstName());
        exist.setLastName(profile.getLastName());
        exist.setPhone(profile.getPhone());
        exist.setEmail(profile.getEmail());
        exist.setAddress(profile.getAddress());
        exist.setCity(profile.getCity());
        exist.setState(profile.getState());
        exist.setZip(profile.getZip());

        return profileRepository.save(exist);
    }
}
