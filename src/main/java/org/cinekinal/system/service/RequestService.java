package org.cinekinal.system.service;

import java.util.List;
import org.cinekinal.system.model.Action;
import org.cinekinal.system.model.AttemptResult;
import org.cinekinal.system.model.Employee;
import org.cinekinal.system.model.Request;
import org.cinekinal.system.repository.RequestRepository;

public class RequestService {

    private final PermissionService permissionService;
    private final RequestRepository requestRepo;

    public RequestService() {
        this(new PermissionService(), new RequestRepository());
    }

    public RequestService(PermissionService permissionService, RequestRepository requestRepo) {
        this.permissionService = permissionService;
        this.requestRepo = requestRepo;
    }

    public AttemptResult attempt(Employee employee, Action action, String reason, Runnable directAction) {
        if (!permissionService.canView(employee, action)) {
            return AttemptResult.UNAUTHORIZED;
        }

        if (permissionService.canExecuteDirectly(employee, action)) {
            directAction.run();
            return AttemptResult.EXECUTED;
        }

        requestRepo.create(employee.getIdEmployee(), action.getDescription(), reason);
        return AttemptResult.REQUESTED;
    }

    public void approve(Request request, Employee approver) {
        requestRepo.respond(request.getIdRequest(), approver.getIdEmployee(), "APROBADA", null);
    }

    public void reject(Request request, Employee approver, String rejectionReason) {
        requestRepo.respond(request.getIdRequest(), approver.getIdEmployee(), "RECHAZADA", rejectionReason);
    }

    public List<Request> getPending() {
        return requestRepo.getPending();
    }

    public List<Request> getMyRequests(Employee employee) {
        return requestRepo.getByEmployee(employee.getIdEmployee());
    }
}
