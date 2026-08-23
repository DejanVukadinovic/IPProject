# Postman checks

Import `Internship-API.postman_collection.json` into Postman, start the backend, and run the collection in order. The collection uses `http://localhost:8080` by default; change the `baseUrl` collection variable if needed.

Each run generates a unique suffix, saves created resource IDs as collection variables, and asserts response status codes and key response fields. The collection deliberately uses the current temporary `passwordHash` request field; this will be replaced by plaintext-password login/registration inputs when authentication is added.

For authentication, import `Authentication-API.postman_collection.json`. Set its `validEmail` and `validPassword` collection variables to an existing account before running requests 03 and 04. It saves the returned JWT as `accessToken` automatically.
