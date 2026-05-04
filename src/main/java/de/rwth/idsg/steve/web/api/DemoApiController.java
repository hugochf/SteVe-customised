package de.rwth.idsg.steve.web.api;

import de.rwth.idsg.steve.ocpp.CommunicationTask;
import de.rwth.idsg.steve.ocpp.OcppVersion;
import de.rwth.idsg.steve.ocpp.RequestResult;
import de.rwth.idsg.steve.repository.TaskStore;
import de.rwth.idsg.steve.repository.TransactionRepository;
import de.rwth.idsg.steve.repository.dto.ChargePointSelect;
import de.rwth.idsg.steve.repository.dto.ConnectorStatus;
import de.rwth.idsg.steve.service.ChargePointHelperService;
import de.rwth.idsg.steve.service.ChargePointServiceClient;
import de.rwth.idsg.steve.service.OcppTagService;
import de.rwth.idsg.steve.web.dto.ConnectorStatusForm;
import de.rwth.idsg.steve.web.dto.ocpp.RemoteStartTransactionParams;
import de.rwth.idsg.steve.web.dto.ocpp.RemoteStopTransactionParams;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping(value = "/api/demo", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class DemoApiController {

    private final ChargePointHelperService chargePointHelperService;
    private final ChargePointServiceClient chargePointServiceClient;
    private final TransactionRepository transactionRepository;
    private final OcppTagService ocppTagService;
    private final TaskStore taskStore;

    @GetMapping("/chargers")
    public List<Map<String, String>> getChargers() {
        return chargePointHelperService.getChargePoints(OcppVersion.V_16)
            .stream()
            .map(cp -> {
                Map<String, String> m = new LinkedHashMap<>();
                m.put("chargeBoxId", cp.getChargeBoxId());
                m.put("ocppProtocol", cp.getOcppProtocol().name());
                return m;
            })
            .collect(Collectors.toList());
    }

    @GetMapping("/chargers/{chargeBoxId}/status")
    public Map<String, Object> getStatus(@PathVariable("chargeBoxId") String chargeBoxId) {
        ConnectorStatusForm form = new ConnectorStatusForm();
        form.setChargeBoxId(chargeBoxId);

        List<ConnectorStatus> statusList = chargePointHelperService.getChargePointConnectorStatus(form);
        List<Map<String, Object>> connectors = statusList.stream()
            .filter(s -> s.getChargeBoxId().equals(chargeBoxId))
            .map(s -> {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("connectorId", s.getConnectorId());
                m.put("status", s.getStatus());
                m.put("errorCode", s.getErrorCode());
                m.put("timestamp", s.getTimeStamp());
                return m;
            })
            .collect(Collectors.toList());

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("chargeBoxId", chargeBoxId);
        result.put("connectors", connectors);
        return result;
    }

    @GetMapping("/chargers/{chargeBoxId}/transactions")
    public List<Integer> getActiveTransactions(@PathVariable("chargeBoxId") String chargeBoxId) {
        return transactionRepository.getActiveTransactionIds(chargeBoxId);
    }

    @GetMapping("/idtags")
    public List<String> getIdTags() {
        return ocppTagService.getActiveIdTags();
    }

    @PostMapping("/chargers/{chargeBoxId}/start")
    public Map<String, Object> remoteStart(@PathVariable("chargeBoxId") String chargeBoxId,
                                           @RequestBody Map<String, Object> body) {
        int connectorId = body.get("connectorId") != null ? ((Number) body.get("connectorId")).intValue() : 1;
        String idTag = (String) body.get("idTag");

        List<ChargePointSelect> cpList = chargePointHelperService
            .getChargePointsWithIds(OcppVersion.V_16, Collections.singletonList(chargeBoxId));

        if (cpList.isEmpty()) {
            throw new RuntimeException("Charge point not found or not connected: " + chargeBoxId);
        }

        RemoteStartTransactionParams params = new RemoteStartTransactionParams();
        params.setChargePointSelectList(Collections.singletonList(cpList.get(0)));
        params.setConnectorId(connectorId);
        params.setIdTag(idTag);

        int taskId = chargePointServiceClient.remoteStartTransaction(params);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("taskId", taskId);
        result.put("status", "SENT");
        return result;
    }

    @PostMapping("/chargers/{chargeBoxId}/stop")
    public Map<String, Object> remoteStop(@PathVariable("chargeBoxId") String chargeBoxId,
                                          @RequestBody Map<String, Object> body) {
        int transactionId = ((Number) body.get("transactionId")).intValue();

        List<ChargePointSelect> cpList = chargePointHelperService
            .getChargePointsWithIds(OcppVersion.V_16, Collections.singletonList(chargeBoxId));

        if (cpList.isEmpty()) {
            throw new RuntimeException("Charge point not found or not connected: " + chargeBoxId);
        }

        RemoteStopTransactionParams params = new RemoteStopTransactionParams();
        params.setChargePointSelectList(Collections.singletonList(cpList.get(0)));
        params.setTransactionId(transactionId);

        int taskId = chargePointServiceClient.remoteStopTransaction(params);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("taskId", taskId);
        result.put("status", "SENT");
        return result;
    }

    @GetMapping("/tasks/{taskId}")
    public Map<String, Object> getTask(@PathVariable("taskId") int taskId) {
        CommunicationTask<?, ?> task = taskStore.get(taskId);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("taskId", taskId);
        result.put("finished", task.isFinished());

        Map<String, Object> results = new HashMap<>();
        for (Map.Entry<String, RequestResult> entry : task.getResultMap().entrySet()) {
            Map<String, String> r = new LinkedHashMap<>();
            r.put("response", entry.getValue().getResponse());
            r.put("errorMessage", entry.getValue().getErrorMessage());
            results.put(entry.getKey(), r);
        }
        result.put("results", results);
        return result;
    }
}
