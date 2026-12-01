package br.edu.ufersa.masterSkewb.features.algorithm;

import br.edu.ufersa.masterSkewb.features.algorithm.dtos.AlgorithmCreate;
import br.edu.ufersa.masterSkewb.features.algorithm.dtos.AlgorithmResponse;
import br.edu.ufersa.masterSkewb.features.algorithm.dtos.AlgorithmResponseWithName;
import br.edu.ufersa.masterSkewb.features.algorithm.dtos.AlgorithmUpdate;
import br.edu.ufersa.masterSkewb.features.algorithm.exceptions.NotSolvedException;
import br.edu.ufersa.masterSkewb.features.auth.dtos.UserResponse;
import br.edu.ufersa.masterSkewb.features.auth.UserDetailServiceExtend;
import br.edu.ufersa.masterSkewb.features.cases.CaseService;
import br.edu.ufersa.masterSkewb.features.cases.dtos.CaseResponse;
import br.edu.ufersa.masterSkewb.features.shared.exception.ResourceNotFoundException;
import br.edu.ufersa.masterSkewb.features.shared.exception.InvalidOperationException;
import br.edu.ufersa.masterSkewb.features.valueObjects.Moves;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
class AlgorithmApplicationService {
    private final AlgorithmRepository algorithmRepository;
    private final CaseService caseService;
    private final AlgorithmDomainService algorithmDomainService;
    private final UserDetailServiceExtend userDetailsService;

    AlgorithmApplicationService(AlgorithmRepository algorithmRepository, CaseService caseService, AlgorithmDomainService algorithmDomainService, UserDetailServiceExtend userDetailsService, UserDetailServiceExtend     userDetailsService1) {
        this.algorithmRepository = algorithmRepository;
        this.caseService = caseService;
        this.algorithmDomainService = algorithmDomainService;
        this.userDetailsService = userDetailsService1;
    }

    public List<AlgorithmResponseWithName> getAlgorithms(long methodId, long caseId) {
        caseService.getCase(caseId, methodId);
        List<Algorithm> algorithms = algorithmRepository.findByCaseId(caseId);
        Map<Long, UserResponse> usersById = userDetailsService.loadUsersByIds(
                algorithms.stream().map(Algorithm::getUserId).distinct().toList()
        );
        return algorithms.stream()
                .map(algorithm -> toResponseWithName(algorithm, usersById.get(algorithm.getUserId())))
                .toList();
    }

    public AlgorithmResponseWithName getAlgorithmById(long methodId, long caseId, long algorithmId) {
        caseService.getCase(caseId, methodId);
        Algorithm algorithm = algorithmRepository.findByIdAndCaseId(algorithmId, caseId).orElseThrow(
                () -> new ResourceNotFoundException("Algoritmo não encontrado")
        );
        return toResponseWithName(algorithm, userDetailsService.loadUserById(algorithm.getUserId()));
    }

    @Transactional
    public AlgorithmResponse createAlgorithm(long userId, long methodId, long caseId, AlgorithmCreate create) {
        CaseResponse caseResponse = caseService.getCase(caseId, methodId);

        String finalMoves = algorithmDomainService.validateAlgorithm(create.moves().moves(), caseResponse.stateId().stateId());

        if (finalMoves == null)
            throw new NotSolvedException("O algoritmo não resolve o caso");

        Moves moves = new Moves(finalMoves);

        if (algorithmRepository.existsAlgorithmByMoves(moves)){
            throw new InvalidOperationException("Algoritmo já existente");
        }

        Algorithm algorithm = algorithmRepository.save(
                new Algorithm(null, userId, caseId, moves));
        return toResponse(algorithm);
    }

    @Transactional
    public AlgorithmResponse updateAlgorithm(long userId, long methodId, long caseId, long algorithmId, AlgorithmUpdate update) {
        CaseResponse caseResponse = caseService.getCase(caseId, methodId);
        algorithmRepository.findByIdAndCaseId(algorithmId, caseId).orElseThrow(
                () -> new ResourceNotFoundException("Algoritmo não encontrado")
        );

        String finalMoves = algorithmDomainService.validateAlgorithm(update.moves().moves(), caseResponse.stateId().stateId());

        if (finalMoves == null) {
            throw new NotSolvedException("O algoritmo não resolve o caso");
        }

        Moves moves = new Moves(finalMoves);

        if (algorithmRepository.existsAlgorithmByMoves(moves)){
            throw new InvalidOperationException("Algoritmo já existente");
        }

        Algorithm algorithm = algorithmRepository.save(
                new Algorithm(algorithmId, userId, caseId, moves));
        return toResponse(algorithm);
    }

    @Transactional
    public void deleteAlgorithm(long methodId, long caseId, long algorithmId) {
        caseService.getCase(caseId, methodId);
        Algorithm algorithm = algorithmRepository.findByIdAndCaseId(algorithmId, caseId).orElseThrow(
                () -> new ResourceNotFoundException("Algoritmo não encontrado")
        );
        algorithmRepository.delete(algorithm);
    }

    private AlgorithmResponse toResponse(Algorithm algorithm) {
        return new AlgorithmResponse(algorithm.getId(), algorithm.getUserId(), algorithm.getCaseId(), algorithm.getMoves());
    }

    private AlgorithmResponseWithName toResponseWithName(Algorithm algorithm, UserResponse user) {
        return new AlgorithmResponseWithName(algorithm.getId(), user.name().name(), algorithm.getCaseId(), algorithm.getMoves());
    }


}
