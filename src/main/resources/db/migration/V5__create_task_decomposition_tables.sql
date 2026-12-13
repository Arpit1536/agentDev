
-- 1. Task decomposition plans
CREATE TABLE task_decomposition_plans (
                                          id UUID PRIMARY KEY,
                                          architecture_plan_id UUID NOT NULL,
                                          plan_summary TEXT,
                                          status VARCHAR(30) NOT NULL,
                                          created_at TIMESTAMP WITH TIME ZONE NOT NULL,
                                          updated_at TIMESTAMP WITH TIME ZONE NOT NULL,

                                          CONSTRAINT fk_task_plan_architecture
                                              FOREIGN KEY (architecture_plan_id)
                                                  REFERENCES architecture_plans(id)
                                                  ON DELETE CASCADE
);

CREATE INDEX idx_task_plan_architecture
    ON task_decomposition_plans(architecture_plan_id);

CREATE INDEX idx_task_plan_status
    ON task_decomposition_plans(status);


-- 2. Development phases
CREATE TABLE development_phases (
                                    id UUID PRIMARY KEY,
                                    plan_id UUID NOT NULL,
                                    name VARCHAR(200) NOT NULL,
                                    description TEXT,
                                    phase_order INTEGER NOT NULL,
                                    created_at TIMESTAMP WITH TIME ZONE NOT NULL,

                                    CONSTRAINT fk_phase_plan
                                        FOREIGN KEY (plan_id)
                                            REFERENCES task_decomposition_plans(id)
                                            ON DELETE CASCADE,

                                    CONSTRAINT uk_phase_order
                                        UNIQUE (plan_id, phase_order)
);

CREATE INDEX idx_phase_plan
    ON development_phases(plan_id);


-- 3. Development tasks
CREATE TABLE development_tasks (
                                   id UUID PRIMARY KEY,
                                   phase_id UUID NOT NULL,
                                   title VARCHAR(250) NOT NULL,
                                   description TEXT,
                                   task_order INTEGER NOT NULL,
                                   priority VARCHAR(30) NOT NULL,
                                   complexity VARCHAR(30) NOT NULL,
                                   status VARCHAR(30) NOT NULL,
                                   estimated_hours DOUBLE PRECISION,
                                   created_at TIMESTAMP WITH TIME ZONE NOT NULL,
                                   updated_at TIMESTAMP WITH TIME ZONE NOT NULL,

                                   CONSTRAINT fk_task_phase
                                       FOREIGN KEY (phase_id)
                                           REFERENCES development_phases(id)
                                           ON DELETE CASCADE,

                                   CONSTRAINT uk_task_order
                                       UNIQUE (phase_id, task_order),

                                   CONSTRAINT chk_estimated_hours
                                       CHECK (estimated_hours IS NULL OR estimated_hours >= 0)
);

CREATE INDEX idx_task_phase
    ON development_tasks(phase_id);

CREATE INDEX idx_task_status
    ON development_tasks(status);

CREATE INDEX idx_task_priority
    ON development_tasks(priority);


-- 4. Task dependencies
CREATE TABLE task_dependencies (
                                   id UUID PRIMARY KEY,
                                   task_id UUID NOT NULL,
                                   depends_on_task_id UUID NOT NULL,
                                   created_at TIMESTAMP WITH TIME ZONE NOT NULL,

                                   CONSTRAINT fk_dependency_task
                                       FOREIGN KEY (task_id)
                                           REFERENCES development_tasks(id)
                                           ON DELETE CASCADE,

                                   CONSTRAINT fk_dependency_prerequisite
                                       FOREIGN KEY (depends_on_task_id)
                                           REFERENCES development_tasks(id)
                                           ON DELETE CASCADE,

                                   CONSTRAINT uk_task_dependency
                                       UNIQUE (task_id, depends_on_task_id),

                                   CONSTRAINT chk_no_self_dependency
                                       CHECK (task_id <> depends_on_task_id)
);

CREATE INDEX idx_dependency_task
    ON task_dependencies(task_id);

CREATE INDEX idx_dependency_prerequisite
    ON task_dependencies(depends_on_task_id);
