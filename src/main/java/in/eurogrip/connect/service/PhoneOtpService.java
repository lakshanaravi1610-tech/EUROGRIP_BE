package in.eurogrip.connect.service;

import in.eurogrip.connect.dto.VerifiedPhoneAccount;
import in.eurogrip.connect.entity.UserRole;

public interface PhoneOtpService {

    void requestCode(String phoneNumber);

    VerifiedPhoneAccount verifyCode(String phoneNumber, String code, UserRole requestedRole);
}
