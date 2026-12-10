
-- Create conversations table
CREATE TABLE conversations (
                               id UUID PRIMARY KEY,
                               title VARCHAR(200) NOT NULL,
                               created_at TIMESTAMP WITH TIME ZONE NOT NULL,
                               updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

-- Create messages table
CREATE TABLE messages (
                          id UUID PRIMARY KEY,
                          conversation_id UUID NOT NULL,
                          message_role VARCHAR(20) NOT NULL,
                          content TEXT NOT NULL,
                          model_name VARCHAR(100),
                          task_type VARCHAR(50),
                          input_tokens BIGINT,
                          output_tokens BIGINT,
                          total_tokens BIGINT,
                          created_at TIMESTAMP WITH TIME ZONE NOT NULL,

                          CONSTRAINT fk_message_conversation
                              FOREIGN KEY (conversation_id)
                                  REFERENCES conversations(id)
                                  ON DELETE CASCADE
);

-- Index for retrieving messages by conversation
CREATE INDEX idx_messages_conversation_created
    ON messages(conversation_id, created_at);

-- Index for retrieving recent conversations
CREATE INDEX idx_conversations_updated_at
    ON conversations(updated_at DESC);
