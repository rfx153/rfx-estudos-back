package rfx_estudos.dto;

import java.time.LocalDate;

public record ProjetoHoraRequestDTO(LocalDate data, Integer minutos, String descricao) {}
