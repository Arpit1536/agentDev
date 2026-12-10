
-- Create requirement sessions table

CREATE TABLE requirement_sessions (

                                      id UUID PRIMARY KEY,

                                      conversation_id UUID NOT NULL,

                                      initial_description TEXT NOT NULL,

                                      finalized_requirements TEXT,

                                      status VARCHAR(40) NOT NULL,

                                      created_at TIMESTAMP WITH TIME ZONE NOT NULL,

                                      updated_at TIMESTAMP WITH TIME ZONE NOT NULL,

                                      CONSTRAINT fk_requirement_conversation
                                          FOREIGN KEY (conversation_id)
                                              REFERENCES conversations(id)
                                              ON DELETE CASCADE
);

-- Index for retrieving sessions by conversation

CREATE INDEX idx_requirement_sessions_conversation
    ON requirement_sessions(conversation_id);

-- Index for filtering sessions by status

CREATE INDEX idx_requirement_sessions_status
    ON requirement_sessions(status);
