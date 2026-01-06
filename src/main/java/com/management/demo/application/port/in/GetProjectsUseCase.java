package com.management.demo.application.port.in;

import com.management.demo.domain.model.Project;
import com.management.demo.domain.model.UserId;

import java.util.List;

public interface GetProjectsUseCase {

    List<Project> getUserProjects(UserId userId);
}
