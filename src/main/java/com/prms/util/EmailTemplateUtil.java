package com.prms.util;

public final class EmailTemplateUtil {

    private EmailTemplateUtil() {
    }

    public static String accountCreatedTemplate(
            String fullName) {

        return """
                Dear %s,

                Your PRMS account has been created successfully.

                You can now login to the system.

                Regards,
                PRMS Team
                """
                .formatted(fullName);
    }
}