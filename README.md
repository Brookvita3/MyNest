# Introduction 
TODO: Give a short introduction of your project. Let this section explain the objectives or the motivation behind this project. 

# Getting Started
TODO: Guide users through getting your code up and running on their own system. In this section you can talk about:
1.	Installation process
2.	Software dependencies
3.	Latest releases
4.	API references

# Build and Test
TODO: Describe and show how to build your code and run the tests. 

# Contribute
TODO: Explain how other users and developers can contribute to make your code better. 

If you want to learn more about creating good readme files then refer the following [guidelines](https://docs.microsoft.com/en-us/azure/devops/repos/git/create-a-readme?view=azure-devops). You can also seek inspiration from the below readme files:
- [ASP.NET Core](https://github.com/aspnet/Home)
- [Visual Studio Code](https://github.com/Microsoft/vscode)
- [Chakra Core](https://github.com/Microsoft/ChakraCore)

your-password
## Setup

### Run PostgresSQL

Open your terminal and execute the following command to start a PostgreSQL container.

```bash
docker run --name QLPM_POSTGRES -d -e POSTGRES_PASSWORD=your-passsword -p 5432:5432 postgres
```
**Note:**
*   The container name (`QLPM_POSTGRES`) and Postgres version can be customized.

### Run Redis

Next, run the following command to start a Redis container.

```bash
docker run --name QLPM_REDIS -p 6379:6379 -d redis redis-server --requirepass your-password
```
**Note:**
*   The container name (`QLPM_REDIS`) and Redis version can be customized.

###  Insert Initial Admin Data

Connect to the PostgreSQL database you just created and execute the following SQL statement to add an initial admin user.

```sql
INSERT INTO users (id, username, password, email, role, sex, phone_number, first_name, last_name, created_at) VALUES (gen_random_uuid(), 'admin', 'admin', 'admin@example.com', 'ADMIN', 'MALE', '1234567890', 'John', 'Doe', NOW());
`````

###  Configure Environment Variables

Create a file named `.env` in the root directory:

```env
VERSION=v1

DB_URL=jdbc:postgresql://localhost:5432/postgres
DB_USER=postgres
DB_PASS=your-password

DOC_URL=http://localhost:8080

SECRET_KEY=your-secret-key
EXPIRE_ACCESS_TIME=600000
EXPIRE_REFRESH_TIME=3000000

REDIS_URL=redis://default:your-password@localhost:6379
REDIS_TIMEOUT=7
```

## 4. API Documentation

The backend API documentation is available via Swagger UI. Ensure the backend server is running and navigate to the following URL:

[http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)