CREATE TABLE users (
                       id BIGSERIAL PRIMARY KEY,
                       email VARCHAR(255) NOT NULL UNIQUE,
                       password_hash VARCHAR(255) NOT NULL,
                       role VARCHAR(30) NOT NULL,
                       active BOOLEAN NOT NULL DEFAULT TRUE,
                       created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE students (
                          id BIGSERIAL PRIMARY KEY,
                          user_id BIGINT NOT NULL UNIQUE REFERENCES users(id),
                          first_name VARCHAR(100) NOT NULL,
                          last_name VARCHAR(100) NOT NULL
);

CREATE TABLE companies (
                           id BIGSERIAL PRIMARY KEY,
                           user_id BIGINT NOT NULL UNIQUE REFERENCES users(id),
                           name VARCHAR(255) NOT NULL,
                           active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE technologies (
                              id BIGSERIAL PRIMARY KEY,
                              name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE internships (
                             id BIGSERIAL PRIMARY KEY,
                             company_id BIGINT NOT NULL REFERENCES companies(id),
                             title VARCHAR(255) NOT NULL,
                             description TEXT NOT NULL,
                             conditions_text TEXT,
                             start_date DATE,
                             end_date DATE,
                             active BOOLEAN NOT NULL DEFAULT TRUE,
                             created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE internship_technologies (
                                         internship_id BIGINT NOT NULL REFERENCES internships(id) ON DELETE CASCADE,
                                         technology_id BIGINT NOT NULL REFERENCES technologies(id),
                                         PRIMARY KEY (internship_id, technology_id)
);

CREATE TABLE student_cvs (
                             id BIGSERIAL PRIMARY KEY,
                             student_id BIGINT NOT NULL REFERENCES students(id),
                             europass_json TEXT NOT NULL,
                             ai_text_snapshot TEXT NOT NULL,
                             pdf_object_key TEXT NOT NULL,
                             active BOOLEAN NOT NULL DEFAULT TRUE,
                             created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE applications (
                              id BIGSERIAL PRIMARY KEY,
                              student_id BIGINT NOT NULL REFERENCES students(id),
                              internship_id BIGINT NOT NULL REFERENCES internships(id),
                              status VARCHAR(30) NOT NULL,
                              applied_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              decided_at TIMESTAMP,
                              UNIQUE(student_id, internship_id)
);

CREATE TABLE work_diary_entries (
                                    id BIGSERIAL PRIMARY KEY,
                                    student_id BIGINT NOT NULL REFERENCES students(id),
                                    application_id BIGINT REFERENCES applications(id),
                                    week_start_date DATE NOT NULL,
                                    activities TEXT NOT NULL,
                                    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE company_feedback (
                                  id BIGSERIAL PRIMARY KEY,
                                  application_id BIGINT NOT NULL REFERENCES applications(id),
                                  comment TEXT NOT NULL,
                                  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE faculty_grades (
                                id BIGSERIAL PRIMARY KEY,
                                student_id BIGINT NOT NULL REFERENCES students(id),
                                application_id BIGINT REFERENCES applications(id),
                                grade VARCHAR(30) NOT NULL,
                                comment TEXT,
                                created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE ai_recommendations (
                                    id BIGSERIAL PRIMARY KEY,
                                    student_id BIGINT NOT NULL REFERENCES students(id),
                                    internship_id BIGINT NOT NULL REFERENCES internships(id),
                                    score NUMERIC(4,3) NOT NULL CHECK (score >= 0 AND score <= 1),
                                    explanation TEXT NOT NULL,
                                    generated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);