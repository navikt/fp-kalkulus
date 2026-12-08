package no.nav.folketrygdloven.kalkulus.domene.håndtering.mapping;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import no.nav.folketrygdloven.kalkulator.modell.typer.Arbeidsgiver;
import no.nav.folketrygdloven.kalkulator.modell.typer.InternArbeidsforholdRefDto;
import no.nav.folketrygdloven.kalkulus.kodeverk.RefusjonKilde;
import no.nav.folketrygdloven.kalkulus.kodeverk.RefusjonUtfall;
import no.nav.folketrygdloven.kalkulus.kodeverk.RefusjonUtfallÅrsak;
import no.nav.folketrygdloven.kalkulus.typer.AktørId;
import no.nav.foreldrepenger.kalkulus.kontrakt.request.håndtering.overstyring.OverstyrRefusjonHåndteringDto;
import no.nav.foreldrepenger.kalkulus.kontrakt.request.håndtering.refusjon.RefusjonOverstyringAndel;
import no.nav.foreldrepenger.kalkulus.kontrakt.request.håndtering.refusjon.RefusjonOverstyringAndel.RefusjonOverstyringPeriode;

class OppdatererDtoMapperTest {

    private static final String ORGNR = "999999999";
    private static final String AKTØR_ID = "1234567891234";
    private static final String ARBEIDSFORHOLD_ID = "6b7c9b3e-2f4a-4c1d-9e8f-0a1b2c3d4e5f";

    @Test
    void skal_mappe_refusjonsoverstyrte_andeler_og_perioder() {
        var dto = new OverstyrRefusjonHåndteringDto(List.of(
            new RefusjonOverstyringAndel(ORGNR, ARBEIDSFORHOLD_ID, RefusjonKilde.SAKSBEHANDLER, List.of(
                new RefusjonOverstyringPeriode(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31), new BigDecimal("12500.50"), RefusjonUtfall.INNVILGET, RefusjonUtfallÅrsak.IKKE_INNENFOR_FRIST),
                new RefusjonOverstyringPeriode(LocalDate.of(2026, 2, 1), LocalDate.of(2026, 2, 28), new BigDecimal("10000.00"), RefusjonUtfall.INNVILGET, RefusjonUtfallÅrsak.IKKE_INNENFOR_FRIST))),
            new RefusjonOverstyringAndel(AKTØR_ID, null, RefusjonKilde.INNTEKTSMELDING, List.of(
                new RefusjonOverstyringPeriode(LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 31), new BigDecimal("9500.25"), RefusjonUtfall.INNVILGET, RefusjonUtfallÅrsak.IKKE_INNENFOR_FRIST)))));

        var resultat = OppdatererDtoMapper.mapOverstyrRefusjonDto(dto);

        assertThat(resultat.getOverstyrteAndeler()).containsExactly(
            new no.nav.folketrygdloven.kalkulator.avklaringsbehov.dto.RefusjonOverstyringAndel(
                Arbeidsgiver.virksomhet(ORGNR),
                InternArbeidsforholdRefDto.ref(ARBEIDSFORHOLD_ID),
                RefusjonKilde.SAKSBEHANDLER,
                List.of(
                    new no.nav.folketrygdloven.kalkulator.avklaringsbehov.dto.RefusjonOverstyringAndel.RefusjonOverstyringPeriode(
                        LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31), new BigDecimal("12500.50"), RefusjonUtfall.INNVILGET, RefusjonUtfallÅrsak.IKKE_INNENFOR_FRIST),
                    new no.nav.folketrygdloven.kalkulator.avklaringsbehov.dto.RefusjonOverstyringAndel.RefusjonOverstyringPeriode(
                        LocalDate.of(2026, 2, 1), LocalDate.of(2026, 2, 28), new BigDecimal("10000.00"), RefusjonUtfall.INNVILGET, RefusjonUtfallÅrsak.IKKE_INNENFOR_FRIST))),
            new no.nav.folketrygdloven.kalkulator.avklaringsbehov.dto.RefusjonOverstyringAndel(
                Arbeidsgiver.person(new AktørId(AKTØR_ID)),
                InternArbeidsforholdRefDto.nullRef(),
                RefusjonKilde.INNTEKTSMELDING,
                List.of(
                    new no.nav.folketrygdloven.kalkulator.avklaringsbehov.dto.RefusjonOverstyringAndel.RefusjonOverstyringPeriode(
                        LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 31), new BigDecimal("9500.25"), RefusjonUtfall.INNVILGET, RefusjonUtfallÅrsak.IKKE_INNENFOR_FRIST))));
    }

    @Test
    void skal_mappe_tom_andelsliste() {
        var resultat = OppdatererDtoMapper.mapOverstyrRefusjonDto(new OverstyrRefusjonHåndteringDto(List.of()));

        assertThat(resultat.getOverstyrteAndeler()).isEmpty();
    }
}
