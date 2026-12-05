package rfx_estudos.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import rfx_estudos.domain.PlanejamentoItemEtapa;
import rfx_estudos.domain.CicloItem;
import rfx_estudos.domain.Material;
import rfx_estudos.domain.PlanejamentoGrupoAssuntoItem;
import rfx_estudos.domain.PlanejamentoMateria;
import rfx_estudos.domain.Registro;
import rfx_estudos.repository.CicloItemRepository;
import rfx_estudos.repository.MaterialRepository;
import rfx_estudos.repository.PlanejamentoGrupoAssuntoItemRepository;
import rfx_estudos.repository.PlanejamentoItemEtapaRepository;
import rfx_estudos.repository.PlanejamentoRepository;
import rfx_estudos.repository.PlanejamentoMaterialEstudoRepository;
import rfx_estudos.repository.PlanejamentoMateriaRepository;
import rfx_estudos.repository.RegistroRepository;

@Service
public class RegistroService {

    private final RegistroRepository registroRepository;
    private final PlanejamentoItemEtapaRepository planejamentoItemEtapaRepository;
    private final PlanejamentoRepository planejamentoRepository;
    private final CicloItemRepository cicloItemRepository;
    private final PlanejamentoMateriaRepository planejamentoMateriaRepository;
    private final PlanejamentoGrupoAssuntoItemRepository itemRepository;
    private final MaterialRepository materialRepository;
    private final PlanejamentoMaterialEstudoRepository vinculoMaterialRepository;

    public RegistroService(
            RegistroRepository registroRepository,
            PlanejamentoItemEtapaRepository planejamentoItemEtapaRepository,
            PlanejamentoRepository planejamentoRepository,
            CicloItemRepository cicloItemRepository,
            PlanejamentoMateriaRepository planejamentoMateriaRepository,
            PlanejamentoGrupoAssuntoItemRepository itemRepository,
            MaterialRepository materialRepository,
            PlanejamentoMaterialEstudoRepository vinculoMaterialRepository) {
        this.registroRepository = registroRepository;
        this.planejamentoItemEtapaRepository = planejamentoItemEtapaRepository;
        this.planejamentoRepository = planejamentoRepository;
        this.cicloItemRepository = cicloItemRepository;
        this.planejamentoMateriaRepository = planejamentoMateriaRepository;
        this.itemRepository = itemRepository;
        this.materialRepository = materialRepository;
        this.vinculoMaterialRepository = vinculoMaterialRepository;
    }

    @Transactional
    public Optional<Registro> criar(Registro registro) {
        EtapaInformada etapaInformada = buscarEtapaDoPlanejamento(registro);
        if (!etapaInformada.valida()) {
            return Optional.empty();
        }

        if (!prepararContextoDoPlanejamento(registro, etapaInformada.etapa())
                || !prepararMaterial(registro, null)) {
            return Optional.empty();
        }

        registro.setId(null);
        registro.setConcluido(Boolean.TRUE.equals(registro.getConcluido()));
        registro.setPlanejamentoEtapa(etapaInformada.etapa());

        Registro criado = registroRepository.saveAndFlush(registro);
        marcarItensDoCiclo(criado);
        concluirEtapaSeSolicitado(
                etapaInformada.etapa(),
                Boolean.TRUE.equals(criado.getConcluido()),
                criado.getDataEstudo());
        return Optional.of(criado);
    }

    @Transactional
    public Optional<Registro> atualizar(Long id, Registro dados) {
        Optional<Registro> registroExistente = registroRepository.findById(id);
        EtapaInformada etapaNova = buscarEtapaDoPlanejamento(dados);

        if (registroExistente.isEmpty() || !etapaNova.valida()) {
            return Optional.empty();
        }

        if (!prepararContextoDoPlanejamento(dados, etapaNova.etapa())
                || !prepararMaterial(dados, registroExistente.get())) {
            return Optional.empty();
        }

        Registro registro = registroExistente.get();
        registro.setMateria(dados.getMateria());
        registro.setAssunto(dados.getAssunto());
        registro.setMaterial(dados.getMaterial());
        registro.setPlanejamento(dados.getPlanejamento());
        registro.setPlanejamentoMateria(dados.getPlanejamentoMateria());
        registro.setPlanejamentoGrupoAssuntoItem(dados.getPlanejamentoGrupoAssuntoItem());
        registro.setTipoRegistro(dados.getTipoRegistro());
        registro.setConcluido(Boolean.TRUE.equals(dados.getConcluido()));
        registro.setPlanejamentoEtapa(etapaNova.etapa());
        registro.setQuestoesFeitas(dados.getQuestoesFeitas());
        registro.setQuestoesAcertadas(dados.getQuestoesAcertadas());
        registro.setDataEstudo(dados.getDataEstudo());
        registro.setHorarioInicio(dados.getHorarioInicio());
        registro.setTempoEstudado(dados.getTempoEstudado());
        registro.setObservacoes(dados.getObservacoes());

        Registro atualizado = registroRepository.saveAndFlush(registro);
        limparConclusoesDoRegistro(atualizado.getId());
        marcarItensDoCiclo(atualizado);
        concluirEtapaSeSolicitado(
                etapaNova.etapa(),
                Boolean.TRUE.equals(atualizado.getConcluido()),
                atualizado.getDataEstudo());
        return Optional.of(atualizado);
    }

    @Transactional
    public boolean excluir(Long id) {
        Optional<Registro> registro = registroRepository.findById(id);
        if (registro.isEmpty()) {
            return false;
        }

        limparConclusoesDoRegistro(id);
        registroRepository.delete(registro.get());
        registroRepository.flush();
        return true;
    }

    private void marcarItensDoCiclo(Registro registro) {
        if (registro.getMateria() == null || registro.getMateria().getId() == null) return;

        Long planejamentoId = registro.getPlanejamento() != null
                ? registro.getPlanejamento().getId()
                : null;
        List<CicloItem> itens = cicloItemRepository.buscarPendentesDoRegistro(
                registro.getMateria().getId(),
                planejamentoId);
        List<CicloItem> primeirosPorCiclo = itens.stream()
                .collect(Collectors.toMap(
                        item -> item.getCiclo().getId(),
                        Function.identity(),
                        (primeiro, outro) -> Comparator.comparing(CicloItem::getOrdem)
                                .compare(primeiro, outro) <= 0 ? primeiro : outro,
                        LinkedHashMap::new))
                .values()
                .stream()
                .toList();
        List<CicloItem> itensParaMarcar = primeirosPorCiclo.stream()
                .filter(item -> cicloItemRepository
                        .findFirstByCicloIdAndConcluidoEmIsNotNullOrderByConcluidoEmDescIdDesc(
                                item.getCiclo().getId())
                        .map(ultimo -> !mesmaAtividade(ultimo, item, registro))
                        .orElse(true))
                .toList();
        LocalDateTime concluidoEm = LocalDateTime.now();
        itensParaMarcar.forEach(item -> {
            item.setRegistroConclusao(registro);
            item.setConcluidoEm(concluidoEm);
        });
        cicloItemRepository.saveAllAndFlush(itensParaMarcar);
    }

    private void limparConclusoesDoRegistro(Long registroId) {
        List<CicloItem> itens = cicloItemRepository.findByRegistroConclusaoId(registroId);
        itens.forEach(item -> {
            item.setRegistroConclusao(null);
            item.setConcluidoEm(null);
        });
        cicloItemRepository.saveAllAndFlush(itens);
    }

    private boolean mesmaAtividade(CicloItem ultimo, CicloItem candidato, Registro registroAtual) {
        Registro registroAnterior = ultimo.getRegistroConclusao();
        if (registroAnterior != null) {
            boolean mesmaMateria = registroAnterior.getMateria() != null
                    && registroAtual.getMateria() != null
                    && registroAnterior.getMateria().getId().equals(registroAtual.getMateria().getId());
            Long grupoAnteriorId = grupoId(registroAnterior);
            Long grupoAtualId = grupoId(registroAtual);
            return mesmaMateria || (grupoAnteriorId != null && grupoAnteriorId.equals(grupoAtualId));
        }

        if (ultimo.getMateria() != null && candidato.getMateria() != null) {
            return ultimo.getMateria().getId().equals(candidato.getMateria().getId());
        }
        if (ultimo.getPlanejamentoGrupoMateria() != null
                && candidato.getPlanejamentoGrupoMateria() != null) {
            return ultimo.getPlanejamentoGrupoMateria().getId()
                    .equals(candidato.getPlanejamentoGrupoMateria().getId());
        }
        return false;
    }

    private Long grupoId(Registro registro) {
        if (registro.getPlanejamentoMateria() == null
                || registro.getPlanejamentoMateria().getPlanejamentoGrupoMateria() == null) {
            return null;
        }
        return registro.getPlanejamentoMateria().getPlanejamentoGrupoMateria().getId();
    }

    private boolean prepararContextoDoPlanejamento(
            Registro registro,
            PlanejamentoItemEtapa etapa) {
        if (registro.getPlanejamento() == null) {
            registro.setPlanejamentoMateria(null);
            registro.setPlanejamentoGrupoAssuntoItem(null);
            return true;
        }

        Long planejamentoId = registro.getPlanejamento().getId();
        if (planejamentoId == null) return false;

        if (etapa != null) {
            PlanejamentoGrupoAssuntoItem itemDaEtapa = etapa.getPlanejamentoGrupoAssuntoItem();
            PlanejamentoMateria materiaDaEtapa = itemDaEtapa
                    .getPlanejamentoGrupoAssunto()
                    .getPlanejamentoMateria();

            if (registro.getPlanejamentoMateria() != null
                    && registro.getPlanejamentoMateria().getId() != null
                    && !registro.getPlanejamentoMateria().getId().equals(materiaDaEtapa.getId())) {
                return false;
            }
            if (registro.getPlanejamentoGrupoAssuntoItem() != null
                    && registro.getPlanejamentoGrupoAssuntoItem().getId() != null
                    && !registro.getPlanejamentoGrupoAssuntoItem().getId().equals(itemDaEtapa.getId())) {
                return false;
            }

            registro.setPlanejamentoMateria(materiaDaEtapa);
            registro.setPlanejamentoGrupoAssuntoItem(itemDaEtapa);
            return true;
        }

        if (registro.getPlanejamentoMateria() == null
                || registro.getPlanejamentoMateria().getId() == null
                || registro.getPlanejamentoGrupoAssuntoItem() == null
                || registro.getPlanejamentoGrupoAssuntoItem().getId() == null) {
            return true;
        }

        Optional<PlanejamentoMateria> materia = planejamentoMateriaRepository
                .findByIdAndPlanejamentoId(
                        registro.getPlanejamentoMateria().getId(),
                        planejamentoId);
        Optional<PlanejamentoGrupoAssuntoItem> item = itemRepository.findById(
                registro.getPlanejamentoGrupoAssuntoItem().getId());
        if (materia.isEmpty() || item.isEmpty()) return false;

        boolean corresponde = item.get().getPlanejamentoGrupoAssunto()
                        .getPlanejamentoMateria().getId().equals(materia.get().getId())
                && registro.getAssunto() != null
                && registro.getAssunto().getId() != null
                && item.get().getAssunto().getId().equals(registro.getAssunto().getId())
                && registro.getMateria() != null
                && registro.getMateria().getId() != null
                && materia.get().getMateria().getId().equals(registro.getMateria().getId());
        if (!corresponde) return false;

        registro.setPlanejamentoMateria(materia.get());
        registro.setPlanejamentoGrupoAssuntoItem(item.get());
        return true;
    }

    private boolean prepararMaterial(Registro dados, Registro registroExistente) {
        if (dados.getMaterial() == null) return true;
        if (dados.getMaterial().getId() == null) return false;

        Optional<Material> material = materialRepository.findById(dados.getMaterial().getId());
        if (material.isEmpty()) return false;

        boolean materialMantido = registroExistente != null
                && registroExistente.getMaterial() != null
                && registroExistente.getMaterial().getId().equals(material.get().getId());
        if (materialMantido) {
            dados.setMaterial(material.get());
            return true;
        }

        if (!Boolean.TRUE.equals(material.get().getAtivo())) return false;

        if (dados.getPlanejamento() != null
                && dados.getPlanejamentoMateria() != null
                && dados.getPlanejamentoMateria().getId() != null
                && dados.getPlanejamentoGrupoAssuntoItem() != null
                && dados.getPlanejamentoGrupoAssuntoItem().getId() != null
                && !vinculoMaterialRepository.materialDisponivel(
                        dados.getPlanejamentoMateria().getId(),
                        dados.getPlanejamentoGrupoAssuntoItem().getId(),
                        material.get().getId())) {
            return false;
        }

        dados.setMaterial(material.get());
        return true;
    }

    private EtapaInformada buscarEtapaDoPlanejamento(Registro registro) {
        if (registro.getPlanejamento() == null) {
            return new EtapaInformada(true, null);
        }

        Long planejamentoId = registro.getPlanejamento().getId();
        Long assuntoId = registro.getAssunto() != null
                ? registro.getAssunto().getId()
                : null;
        Long tipoRegistroId = registro.getTipoRegistro() != null
                ? registro.getTipoRegistro().getId()
                : null;

        if (planejamentoId == null || assuntoId == null || tipoRegistroId == null) {
            return new EtapaInformada(false, null);
        }

        if (!planejamentoRepository.existsByIdAndAtivoTrue(planejamentoId)) {
            return new EtapaInformada(false, null);
        }

        if (registro.getPlanejamentoEtapa() != null
                && registro.getPlanejamentoEtapa().getId() != null) {
            Optional<PlanejamentoItemEtapa> etapaInformada = planejamentoItemEtapaRepository
                    .findById(registro.getPlanejamentoEtapa().getId());
            if (etapaInformada.isEmpty()) {
                return new EtapaInformada(false, null);
            }

            PlanejamentoItemEtapa etapa = etapaInformada.get();
            boolean correspondeAoRegistro = etapa.getTipoRegistro().getId().equals(tipoRegistroId)
                    && etapa.getPlanejamentoGrupoAssuntoItem().getAssunto().getId()
                            .equals(assuntoId)
                    && etapa.getPlanejamentoGrupoAssuntoItem()
                            .getPlanejamentoGrupoAssunto()
                            .getPlanejamentoMateria()
                            .getPlanejamento()
                            .getId()
                            .equals(planejamentoId);
            return new EtapaInformada(correspondeAoRegistro, correspondeAoRegistro ? etapa : null);
        }

        List<PlanejamentoItemEtapa> etapas = planejamentoItemEtapaRepository
                .findByPlanejamentoAssuntoETipoRegistro(
                        planejamentoId,
                        assuntoId,
                        tipoRegistroId);

        if (etapas.isEmpty()) {
            return new EtapaInformada(true, null);
        }

        if (etapas.size() > 1) {
            return new EtapaInformada(false, null);
        }

        return new EtapaInformada(true, etapas.get(0));
    }

    private void concluirEtapaSeSolicitado(
            PlanejamentoItemEtapa etapa,
            boolean sessaoConcluida,
            LocalDate dataConclusao) {
        if (etapa == null || !sessaoConcluida || Boolean.TRUE.equals(etapa.getConcluida())) {
            return;
        }

        etapa.setConcluida(true);
        etapa.setDataConcluida(dataConclusao);
        planejamentoItemEtapaRepository.save(etapa);
    }

    private record EtapaInformada(boolean valida, PlanejamentoItemEtapa etapa) {}
}
