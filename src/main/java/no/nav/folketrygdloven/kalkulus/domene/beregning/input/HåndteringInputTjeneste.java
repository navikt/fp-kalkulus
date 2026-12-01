package no.nav.folketrygdloven.kalkulus.domene.beregning.input;

import java.util.Objects;
import java.util.Optional;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import no.nav.folketrygdloven.kalkulator.input.BeregningsgrunnlagInput;
import no.nav.folketrygdloven.kalkulator.input.HåndterBeregningsgrunnlagInput;
import no.nav.folketrygdloven.kalkulus.domene.entiteter.beregningsgrunnlag.BeregningsgrunnlagGrunnlagEntitet;
import no.nav.folketrygdloven.kalkulus.domene.entiteter.kobling.KoblingEntitet;
import no.nav.folketrygdloven.kalkulus.domene.mapFraEntitet.FordelingsgrunnlagMapperTilFtberegning;
import no.nav.folketrygdloven.kalkulus.domene.tjeneste.fordeling.FordelingsgrunnlagRepository;
import no.nav.folketrygdloven.kalkulus.kodeverk.BeregningsgrunnlagTilstand;
import no.nav.folketrygdloven.kalkulus.domene.mapFraEntitet.BehandlingslagerTilKalkulusMapper;
import no.nav.folketrygdloven.kalkulus.domene.mappers.MapFraKalkulator;
import no.nav.folketrygdloven.kalkulus.domene.tjeneste.beregningsgrunnlag.BeregningsgrunnlagRepository;
import no.nav.folketrygdloven.kalkulus.domene.tjeneste.kobling.KoblingRepository;
import no.nav.foreldrepenger.kalkulus.kontrakt.request.input.KalkulatorInputDto;

@ApplicationScoped
public class HåndteringInputTjeneste {

    private BeregningsgrunnlagRepository beregningsgrunnlagRepository;
    private FordelingsgrunnlagRepository fordelingsgrunnlagRepository;
    private KoblingRepository koblingRepository;

    public HåndteringInputTjeneste() {
        // CDI
    }

    @Inject
    public HåndteringInputTjeneste(BeregningsgrunnlagRepository beregningsgrunnlagRepository,
                                   FordelingsgrunnlagRepository fordelingsgrunnlagRepository,
                                   KoblingRepository koblingRepository) {
        this.beregningsgrunnlagRepository = beregningsgrunnlagRepository;
        this.fordelingsgrunnlagRepository = fordelingsgrunnlagRepository;
        this.koblingRepository = koblingRepository;
    }

    public BeregningsgrunnlagInput lagBeregningsgrunnlagInput(Long koblingId, KalkulatorInputDto inputDto, BeregningsgrunnlagTilstand tilstand) {
        Objects.requireNonNull(koblingId, "koblingId");
        var koblingEntitet = koblingRepository.hentKoblingMedId(koblingId)
            .orElseThrow(() -> new IllegalStateException("Skal ha kobling for id" + koblingId));
        var grunnlagEntitet = beregningsgrunnlagRepository.hentBeregningsgrunnlagGrunnlagEntitet(koblingId)
            .orElseThrow(() -> new IllegalStateException("Skal ha grunnlag for kobling " + koblingId));
        var grunnlagFraForrigeOppdatering = beregningsgrunnlagRepository.hentSisteBeregningsgrunnlagGrunnlagEntitetForKobling(koblingId, tilstand,
            null);
        return lagHåndteringBeregningsgrunnlagInput(koblingEntitet, inputDto, grunnlagEntitet, tilstand, grunnlagFraForrigeOppdatering);
    }

    private HåndterBeregningsgrunnlagInput lagHåndteringBeregningsgrunnlagInput(KoblingEntitet kobling,
                                                                                KalkulatorInputDto input,
                                                                                BeregningsgrunnlagGrunnlagEntitet aktivGrunnlagEntitet,
                                                                                BeregningsgrunnlagTilstand tilstand,
                                                                                Optional<BeregningsgrunnlagGrunnlagEntitet> grunnlagFraHåndteringTilstand) {
        BeregningsgrunnlagInput beregningsgrunnlagInput = MapFraKalkulator.mapFraKalkulatorInputTilBeregningsgrunnlagInput(kobling, input,
            Optional.of(aktivGrunnlagEntitet));
        var fordelingGrunnlag = fordelingsgrunnlagRepository.hentAktivtGrunnlag(kobling.getId())
            .map(FordelingsgrunnlagMapperTilFtberegning::mapGrunnlag)
            .orElse(null);
        return new HåndterBeregningsgrunnlagInput(beregningsgrunnlagInput.medFordelingGrunnlag(fordelingGrunnlag), tilstand).medForrigeGrunnlagFraHåndtering(
            grunnlagFraHåndteringTilstand.map(BehandlingslagerTilKalkulusMapper::mapGrunnlag).orElse(null));
    }


}
