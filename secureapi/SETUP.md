# Client Credentials OAuth Flow with Keycloak and Springboot Rest Endpoints

‼️The instructions worked for running the keycloak in Docker and running the backend directly in the laptop. 
‼️The connectivity didnt work when both the services ran inside docker. The issuer uri does not match between the token from keycloak and the springboot validation of the issuer uri.

# Local Setup #
## 1. Keycloak Setup
Run the following to start Keycloak. and the Spring boot application
```
cd secureapi
docker compose up keycloak -d
```

```
http://localhost:9090
```
Login with:
username: admin
password: admin

### Configure Keycloak Realm and Client
- Realm Name: a001-demo-realm
Client  settings:
- Client ID: a001-demo-client
- Client Type: OpenID Connect
- Access Type: Confidential

- Settings → Capability Config:
- Enable:
✅ Client authentication
✅ Service accounts roles
- Disable:
❌ Standard flow
❌ Direct access grants
- Create a Client role **a001-client-role** and assign it to the service account of the client. Only by assigning the role to the client, it will get reflected in the JWT
👉 This ensures pure client_credentials flow

### Test Token Endpoint
Replace with the correct client secret
``` 
curl -X POST "http://localhost:9090/realms/a001-demo-realm/protocol/openid-connect/token" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "grant_type=client_credentials" \
  -d "client_id=a001-demo-client" \
  -d "client_secret=<CLIENT_SECRET>"
```

or in a single line

```
curl -X POST "http://localhost:9090/realms/a001-demo-realm/protocol/openid-connect/token" -H "Content-Type: application/x-www-form-urlencoded" -d "grant_type=client_credentials" -d "client_id=a001-demo-client" -d "client_secret=<CLIENT_SECRET>"
```

### SAMPLE RESPONSE:

```json
{"access_token":"eyJhbGciOiJSUzI1NiIsInR5cCIgOiAiSldUIiwia2lkIiA6ICJpUmdKRGV4YzdkVTRrV2FNZEpiUUs5VEZycXhjVEczV3FmemF2cXh2eXljIn0.eyJleHAiOjE3Nzg0ODAxODEsImlhdCI6MTc3ODQ3OTg4MSwianRpIjoidHJydGNjOjJmZDhjNTRmLTA1ODktYzVmNi05NzE3LWRkNWJlZGIxMDQyMiIsImlzcyI6Imh0dHA6Ly9sb2NhbGhvc3Q6OTA5MC9yZWFsbXMvYTAwMS1kZW1vLXJlYWxtIiwiYXVkIjoiYWNjb3VudCIsInN1YiI6ImM2NzhhM2U2LTRkY2YtNDY3My1hYmVhLWRhNzBjOGM2YjgwZSIsInR5cCI6IkJlYXJlciIsImF6cCI6ImEwMDEtZGVtby1jbGllbnQiLCJhY3IiOiIxIiwiYWxsb3dlZC1vcmlnaW5zIjpbIi8qIl0sInJlYWxtX2FjY2VzcyI6eyJyb2xlcyI6WyJkZWZhdWx0LXJvbGVzLWEwMDEtZGVtby1yZWFsbSIsIm9mZmxpbmVfYWNjZXNzIiwidW1hX2F1dGhvcml6YXRpb24iXX0sInJlc291cmNlX2FjY2VzcyI6eyJhMDAxLWRlbW8tY2xpZW50Ijp7InJvbGVzIjpbImEwMDEtY2xpZW50LXJvbGUiXX0sImFjY291bnQiOnsicm9sZXMiOlsibWFuYWdlLWFjY291bnQiLCJtYW5hZ2UtYWNjb3VudC1saW5rcyIsInZpZXctcHJvZmlsZSJdfX0sInNjb3BlIjoicHJvZmlsZSBlbWFpbCIsImVtYWlsX3ZlcmlmaWVkIjpmYWxzZSwiY2xpZW50SG9zdCI6IjE3Mi4xOC4wLjEiLCJwcmVmZXJyZWRfdXNlcm5hbWUiOiJzZXJ2aWNlLWFjY291bnQtYTAwMS1kZW1vLWNsaWVudCIsImNsaWVudEFkZHJlc3MiOiIxNzIuMTguMC4xIiwiY2xpZW50X2lkIjoiYTAwMS1kZW1vLWNsaWVudCJ9.DQdbjcbfF1wB--2oLWMv-A0v5tiNiRHQsKjUzKiXsedURmCpT0yVQGbyphKzogS3Uh7z1RvLsholIyI_tgSJc5So1V8hpNWfOJFx3SbHucEut1FD2LF0cINXHP9TG3uhOpGOCpOaN-51ok_1foyfUrjKWxXhGHcHnge6n3tPZAcZRBt_A_o1GhXU78OsRY5I2_uBtkaH6ckrrNuGC5jxMVs1SOUYqJX400JD36WqslSl9ajvP_Df3BPhvguhdVzRQiCDcJNrd80Txd-YtXI_AkloRpqOqKV8wfuEBD-tP7sySTJ5utBjw1ucPO2FCBeIZ-39P-c2nyXKKxK20RQPwA","expires_in":300,"refresh_expires_in":0,"token_type":"Bearer","not-before-policy":0,"scope":"profile email"}
```

## Use this JWT token to access the Secure API
```
export MY_TOKEN=<JWT Token>
curl -v -H "Authorization: Bearer $MY_TOKEN" http://localhost:8080/greeting/secure
```

# Spring Boot Backend - Simple Resource Server

## Build and Run locally
You can run this from IntelliJ or in a terminal
```
mvn clean package -Dmaven.test.skip=true
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

## Build, Containerize and Run in Docker
Though the application ran in docker, the connectivity to Keycloak(which ran in docker) failed and IS INCOMPLETE (even when run using a docker compose file)
‼️SKIP THIS

```
docker build -t secureapi:1.0 .
docker images
docker run -p 8080:8080 -e SPRING_PROFILES_ACTIVE=docker secureapi:1.0
```

## Test the Backend 
### (Public Endpoint)
```
curl "http://localhost:8080/greeting/public"
```

### (Private Endpoint)
Call the Keycloak Token endpoint and get the Access Token'
```
curl -X POST "http://localhost:9090/realms/a001-demo-realm/protocol/openid-connect/token" -H "Content-Type: application/x-www-form-urlencoded" -d "grant_type=client_credentials" -d "client_id=a001-demo-client" -d "client_secret=VGnk6wiaS1VapoAJpNxkVqGCVGuboaMm"
```

Set environment variable with the access token and call the API. This should give the response 'Secure Endpoint'

```bash
export MY_TOKEN=<JWT token>
curl -v -H "Authorization: Bearer $MY_TOKEN" http://localhost:8080/greeting/secure
```
