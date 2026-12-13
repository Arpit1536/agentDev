-- =====================================================
-- 1. PROJECTS
-- =====================================================

CREATE TABLE projects (
                          id UUID PRIMARY KEY,
                          name VARCHAR(200) NOT NULL,
                          description TEXT,
                          status VARCHAR(30) NOT NULL,
                          created_at TIMESTAMP WITH TIME ZONE NOT NULL,
                          updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_projects_status
    ON projects(status);


-- =====================================================
-- 2. LINK CONVERSATIONS TO PROJECTS
-- =====================================================

ALTER TABLE conversations
    ADD COLUMN project_id UUID;

ALTER TABLE conversations
    ADD CONSTRAINT fk_conversation_project
        FOREIGN KEY (project_id)
            REFERENCES projects(id)
            ON DELETE SET NULL;

CREATE INDEX idx_conversation_project
    ON conversations(project_id);


-- =====================================================
-- 3. PROJECT CONTEXTS
-- =====================================================

CREATE TABLE project_contexts (
                                  id UUID PRIMARY KEY,

                                  project_id UUID NOT NULL,

                                  context_type VARCHAR(40) NOT NULL,

                                  title VARCHAR(250) NOT NULL,

                                  content TEXT NOT NULL,

                                  source_type VARCHAR(50),

                                  source_id UUID,

                                  importance INTEGER NOT NULL DEFAULT 3,

                                  token_count INTEGER NOT NULL DEFAULT 0,

                                  is_active BOOLEAN NOT NULL DEFAULT TRUE,

                                  created_at TIMESTAMP WITH TIME ZONE NOT NULL,

                                  updated_at TIMESTAMP WITH TIME ZONE NOT NULL,

                                  CONSTRAINT fk_context_project
                                      FOREIGN KEY (project_id)
                                          REFERENCES projects(id)
                                          ON DELETE CASCADE,

                                  CONSTRAINT chk_context_importance
                                      CHECK (importance BETWEEN 1 AND 5),

                                  CONSTRAINT chk_context_token_count
                                      CHECK (token_count >= 0)
);

CREATE INDEX idx_context_project
    ON project_contexts(project_id);

CREATE INDEX idx_context_type
    ON project_contexts(context_type);

CREATE INDEX idx_context_source
    ON project_contexts(source_type, source_id);

CREATE INDEX idx_context_active
    ON project_contexts(is_active);


-- =====================================================
-- 4. PROJECT MEMORIES
-- =====================================================

CREATE TABLE project_memories (
                                  id UUID PRIMARY KEY,

                                  project_id UUID NOT NULL,

                                  memory_type VARCHAR(40) NOT NULL,

                                  content TEXT NOT NULL,

                                  version INTEGER NOT NULL DEFAULT 1,

                                  source_conversation_id UUID,

                                  created_at TIMESTAMP WITH TIME ZONE NOT NULL,

                                  updated_at TIMESTAMP WITH TIME ZONE NOT NULL,

                                  CONSTRAINT fk_memory_project
                                      FOREIGN KEY (project_id)
                                          REFERENCES projects(id)
                                          ON DELETE CASCADE,

                                  CONSTRAINT fk_memory_conversation
                                      FOREIGN KEY (source_conversation_id)
                                          REFERENCES conversations(id)
                                          ON DELETE SET NULL,

                                  CONSTRAINT uk_project_memory_type
                                      UNIQUE (project_id, memory_type),

                                  CONSTRAINT chk_memory_version
                                      CHECK (version >= 1)
);

CREATE INDEX idx_memory_project
    ON project_memories(project_id);

CREATE INDEX idx_memory_type
    ON project_memories(memory_type);