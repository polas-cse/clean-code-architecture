package com.clean.code.architecture.config;

import com.clean.code.architecture.common.enums.Role;
import com.clean.code.architecture.common.enums.UserStatus;
import io.r2dbc.spi.ConnectionFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.data.convert.WritingConverter;
import org.springframework.data.r2dbc.convert.R2dbcCustomConversions;
import org.springframework.data.r2dbc.dialect.DialectResolver;
import org.springframework.data.r2dbc.dialect.R2dbcDialect;

import java.util.Arrays;

/**
 * R2DBC configuration.
 *
 * Registers custom converters for:
 *  - Role enum <-> String (DB column type VARCHAR)
 *  - UserStatus enum <-> String
 */
@Configuration
public class R2dbcConfig {

    @Bean
    public R2dbcCustomConversions r2dbcCustomConversions(ConnectionFactory connectionFactory) {
        R2dbcDialect dialect = DialectResolver.getDialect(connectionFactory);
        return R2dbcCustomConversions.of(dialect, Arrays.asList(
                new StringToRoleConverter(),
                new RoleToStringConverter(),
                new StringToUserStatusConverter(),
                new UserStatusToStringConverter()
        ));
    }

    // ==================== Role Converters ====================

    @ReadingConverter
    static class StringToRoleConverter implements Converter<String, Role> {
        @Override
        public Role convert(String source) {
            return Role.valueOf(source);
        }
    }

    @WritingConverter
    static class RoleToStringConverter implements Converter<Role, String> {
        @Override
        public String convert(Role source) {
            return source.name();
        }
    }

    // ==================== UserStatus Converters ====================

    @ReadingConverter
    static class StringToUserStatusConverter implements Converter<String, UserStatus> {
        @Override
        public UserStatus convert(String source) {
            return UserStatus.valueOf(source);
        }
    }

    @WritingConverter
    static class UserStatusToStringConverter implements Converter<UserStatus, String> {
        @Override
        public String convert(UserStatus source) {
            return source.name();
        }
    }
}
