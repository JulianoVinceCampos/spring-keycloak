# spring-keycloak

API REST protegida por JWT via Keycloak. Java 21 + Spring Boot 3 + Clean Architecture simplificada.

---

## Estrutura

```
src/main/java/com/iamlab/
├── IamLabApplication.java
├── domain/
│   └── model/
│       └── UserPrincipal.java          ← entidade de domínio
├── application/
│   └── usecase/
│       └── GetCurrentUserUseCase.java  ← regra de negócio
├── infrastructure/
│   └── security/
│       └── SecurityConfig.java         ← config Spring Security + JWT
└── entrypoint/
    └── controller/
        └── ApiController.java          ← HTTP endpoints
```

---

## PASSO 1 — Subir o Keycloak

```bash
docker-compose up -d
```

Aguarde ~30s e acesse: http://localhost:8080

---

## PASSO 2 — Configurar o Keycloak

Faça login com `admin` / `admin` e execute:

### Criar Realm
- Sidebar > **Create Realm**
- Name: `iam-realm` → **Create**

### Criar Client
- Menu **Clients** > **Create client**
- Client ID: `spring-client`
- Client authentication: **ON** (confidential)
- Authentication flow: marque **Direct access grants**
- **Save**

### Criar Roles (Realm Roles)
- Menu **Realm roles** > **Create role**
- Crie: `USER`
- Crie: `ADMIN`

### Criar Usuário
- Menu **Users** > **Create new user**
- Username: `test` → **Create**
- Aba **Credentials** > **Set password**: `123456`, Temporary: **OFF**
- Aba **Role mapping** > **Assign role** > selecione `USER`

---

## PASSO 3 — Rodar a aplicação

```bash
mvn spring-boot:run
```

A API sobe na porta **8081**.

---

## PASSO 4 — Testar

### Gerar token
```bash
curl -s -X POST http://localhost:8080/realms/iam-realm/protocol/openid-connect/token \
  -d "client_id=spring-client" \
  -d "username=test" \
  -d "password=123456" \
  -d "grant_type=password" | jq -r '.access_token'
```

> Substitua `TOKEN` pelo valor retornado nos comandos abaixo.

### Endpoint público (sem token)
```bash
curl http://localhost:8081/api/public
# {"message":"Public access"}
```

### Endpoint autenticado
```bash
curl http://localhost:8081/api/user \
  -H "Authorization: Bearer TOKEN"
# {"message":"Authenticated access","username":"test","roles":["USER",...]}
```

### Endpoint admin (403 com user comum, 200 apenas com role ADMIN)
```bash
curl http://localhost:8081/api/admin \
  -H "Authorization: Bearer TOKEN"
# 403 Forbidden
```

Para testar o `/api/admin` com sucesso: crie um segundo usuário, atribua a role `ADMIN`, gere token dele e use.

---

## Endpoints

| Método | Path         | Proteção         |
|--------|--------------|------------------|
| GET    | /api/public  | Público          |
| GET    | /api/user    | JWT válido       |
| GET    | /api/admin   | JWT + role ADMIN |
