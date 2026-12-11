
CREATE TABLE architecture_plans (

                                    id UUID PRIMARY KEY,

                                    requirement_session_id UUID NOT NULL,

                                    architecture_content TEXT,

                                    status VARCHAR(30) NOT NULL,

                                    created_at TIMESTAMP WITH TIME ZONE NOT NULL,

                                    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,

                                    CONSTRAINT fk_architecture_requirement
                                        FOREIGN KEY (requirement_session_id)
                                            REFERENCES requirement_sessions(id)
                                            ON DELETE CASCADE

);

CREATE INDEX idx_architecture_requirement_session
    ON architecture_plans(requirement_session_id);

CREATE INDEX idx_architecture_plan_status
    ON architecture_plans(status);
