package br.edu.ufersa.masterSkewb.features.algorithm.dtos;

import br.edu.ufersa.masterSkewb.features.valueObjects.Moves;
import jakarta.validation.Valid;

public record AlgorithmResponseWithName(long id, String userName, long caseId, @Valid Moves moves){
}
