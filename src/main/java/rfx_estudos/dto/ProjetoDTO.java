package rfx_estudos.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import rfx_estudos.domain.Categoria;
import rfx_estudos.domain.Material;
import rfx_estudos.domain.Materia;
import rfx_estudos.domain.ProjetoEtapa;
import rfx_estudos.domain.ProjetoEtapaHistorico;
import rfx_estudos.domain.ProjetoHora;
import rfx_estudos.domain.ProjetoLink;
import rfx_estudos.domain.ProjetoObservacao;
import rfx_estudos.domain.Planejamento;
import rfx_estudos.domain.Registro;

public record ProjetoDTO(
        Long id,
        Categoria categoria,
        String nome,
        String objetivo,
        LocalDate dataInicio,
        LocalDate dataFim,
        String status,
        String prioridade,
        List<Materia> materias,
        List<Material> materiais,
        List<Planejamento> planejamentos,
        List<ProjetoEtapa> etapas,
        List<ProjetoHora> horas,
        List<ProjetoLink> links,
        List<ProjetoObservacao> observacoes,
        List<ProjetoEtapaHistorico> historicoEtapas,
        List<Registro> registros,
        int progresso,
        int minutosRegistros,
        int totalMinutos,
        LocalDateTime criadoEm,
        LocalDateTime atualizadoEm) {}
