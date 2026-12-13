package com.example.mymechanics.service;

import com.example.mymechanics.dto.request.CreateUserRequest;
import com.example.mymechanics.dto.response.CreateUserResponse;
import jakarta.ws.rs.core.Response;
import org.keycloak.admin.client.CreatedResponseUtil;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class UserService {

    private final Keycloak keycloak;

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    @Value("${keycloak.realm}")
    private String realm;

    public UserService(Keycloak keycloak){
        this.keycloak = keycloak;
    }

    public CreateUserResponse createUser(CreateUserRequest request){
        CredentialRepresentation credential = new CredentialRepresentation();

        credential.setType(CredentialRepresentation.PASSWORD);
        credential.setValue(request.password());
        credential.setTemporary(false);

        UserRepresentation user = new UserRepresentation();

        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setEnabled(true);
        user.setEmailVerified(false);
        user.setCredentials(List.of(credential));

        UsersResource userResource = keycloak.realm(realm).users();

        try (Response response = userResource.create(user)){

            int status = response.getStatus();

            log.info("Keycloak response status: {}", status);

            if (response.getStatus() == 201){
                String userId = CreatedResponseUtil.getCreatedId(response);

                return new CreateUserResponse(
                        userId,
                        request.username(),
                        request.email(),
                        "User created successfully"
                );
            }

            log.error("Keycloak User creation failed. Status: {}", status);

            if (response.getStatus() == 409){
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Username or email already exists"
                );
            }
            if (response.getStatus() == 400){
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid user details or password policy violation"
                );
            }
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Failed to create user in keycloak"
            );
        }
    }
}
