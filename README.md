# Spring Boot AWS S3 File Management API

A Java Spring Boot REST API for managing files in Amazon S3. This project demonstrates integrating the AWS SDK for Java v2 with a backend application, including temporary access to private files through presigned URLs.

## Features

- Upload files to an S3 bucket
- Download files through the Spring Boot API
- Generate presigned GET URLs to open or download files directly from S3
- Delete an S3 object using its object key
- Replace an existing object by uploading new content with the same key

> **Note:** Edit this list to match the endpoints currently implemented in your repository. A list-objects endpoint is not documented here because its implementation has not been confirmed.

## Tech Stack

- Java
- Spring Boot
- AWS SDK for Java v2 (`S3Client`, `S3Presigner`)
- Amazon S3
- Maven or Gradle (use the one included in this repository)

## How It Works

### Direct upload / download through the backend

1. A client sends a file to the Spring Boot API.
2. The backend uploads the file to S3 using `S3Client.putObject`.
3. For a normal download, the backend retrieves the object from S3 and returns its content to the client.

### Presigned download URL

1. A client requests access to an object.
2. The backend verifies authorization and generates a short-lived presigned GET URL using `S3Presigner`.
3. The client uses that URL to fetch the object directly from S3 without transferring the file through Spring Boot.

## Configuration

1. Create an S3 bucket in your AWS account.
2. Configure AWS credentials **outside the source code**, for example using an AWS profile locally or an IAM role on AWS.
3. Grant only required permissions on the intended bucket/objects (for example, `s3:GetObject`, `s3:PutObject`, and `s3:DeleteObject` for the implemented operations).
4. Set your AWS Region and the bucket name using your application's configuration.

Example **non-secret** application configuration (adjust property names to match your code):

```properties
aws.s3.bucket-name=${S3_BUCKET_NAME}
aws.region=${AWS_REGION}
```

## Running Locally

Clone this repository and open the root project directory in a terminal.

**For Maven projects:**

```bash
./mvnw spring-boot:run
```

**For Gradle projects:**

```bash
./gradlew bootRun
```

On Windows, use `mvnw.cmd` or `gradlew.bat` respectively. If the repository does not include the wrapper, use your installed Maven or Gradle command instead.

## REST API

The following routes are **examples based on the controller design discussed during development**. Update them to match your actual source code before publishing.

| Method | Example endpoint | Purpose |
| --- | --- | --- |
| `POST` | `/api/files/upload` | Upload a multipart file |
| `GET` | `/api/files/download/{key}` | Download an object through the backend |
| `GET` | `/api/files/presigned-url?key=...` | Get a presigned download URL |
| `PUT` | `/api/files/update/key` | Replace an object using its key and a multipart file |
| `DELETE` | `/api/files/delete/key=...` | Delete an object by key |

Example delete request:

```http
DELETE http://localhost:8080/api/s3/delete?key=documents/resume.pdf
```

Example update request in Postman:

- Method: `PUT`
- URL: `http://localhost:8080/api/s3/update/`
- Body: `form-data`
  - `key` (Text): `documents/resume.pdf`
  - `file` (File): choose the replacement file

For object keys containing spaces, slashes, or special characters, URL-encode parameters as needed.

## Important Notes

- S3 identifies an object by its **key** within a bucket.
- Uploading with an existing key replaces the current object contents. With bucket versioning enabled, S3 retains prior versions.
- For a presigned GET URL, the browser may display a PDF or image inline or download the file depending on its content type and response headers.
- Treat presigned URLs as temporary secrets: anyone who obtains a valid URL may be able to use it before expiration.
- Validate file size/type and check authorization before allowing uploads, downloads, replacements, or deletions.
- This is a learning/portfolio project; production use requires additional validation, tests, monitoring, and error handling.

## Future Improvements

- List objects within an allowed prefix
- Store object metadata in PostgreSQL
- Add integration tests and structured error responses
- Generate presigned PUT URLs for direct client-to-S3 uploads

## Author

Karthik
