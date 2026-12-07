package com.techmanage.config;

import com.techmanage.security.TestCredentials;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ApiSecurityConfigTest {
    private final ApiSecurityConfig config=new ApiSecurityConfig();
    private final String reader=TestCredentials.hash(TestCredentials.READER);
    private final String editor=TestCredentials.hash(TestCredentials.EDITOR);
    private final String admin=TestCredentials.hash(TestCredentials.ADMIN);

    @Test void absentHashFailsBeforeBuildingSecurityChain() {
        assertThrows(IllegalArgumentException.class,()->config.apiSecurity(null,"",editor,admin));
    }
    @Test void malformedHashFailsBeforeBuildingSecurityChain() {
        assertThrows(IllegalArgumentException.class,()->config.apiSecurity(null,reader,"not-a-hash",admin));
    }
    @Test void equalHashesFailBeforeBuildingSecurityChain() {
        assertThrows(IllegalArgumentException.class,()->config.apiSecurity(null,reader,reader,admin));
    }
}
