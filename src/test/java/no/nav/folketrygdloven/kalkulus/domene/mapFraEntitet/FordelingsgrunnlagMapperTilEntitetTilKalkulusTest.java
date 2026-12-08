package no.nav.folketrygdloven.kalkulus.domene.mapFraEntitet;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import no.nav.folketrygdloven.kalkulator.modell.refusjon.FordelingGrunnlag;
import no.nav.folketrygdloven.kalkulator.modell.refusjon.Refusjonsandel;
import no.nav.folketrygdloven.kalkulator.modell.refusjon.Refusjonsperiode;
import no.nav.folketrygdloven.kalkulator.modell.typer.Arbeidsgiver;
import no.nav.folketrygdloven.kalkulator.modell.typer.Beløp;
import no.nav.folketrygdloven.kalkulator.modell.typer.InternArbeidsforholdRefDto;
import no.nav.folketrygdloven.kalkulator.tid.Intervall;
import no.nav.folketrygdloven.kalkulus.domene.mapTilEntitet.FordelingsgrunnlagMapperTilEntitet;
import no.nav.folketrygdloven.kalkulus.felles.JournalpostId;
import no.nav.folketrygdloven.kalkulus.kodeverk.RefusjonKilde;
import no.nav.folketrygdloven.kalkulus.kodeverk.RefusjonUtfall;
import no.nav.folketrygdloven.kalkulus.kodeverk.RefusjonUtfallÅrsak;
import no.nav.folketrygdloven.kalkulus.typer.AktørId;

class FordelingsgrunnlagMapperTilEntitetTilKalkulusTest {

    @Test
    void skal_mappe_entitet_tilbake_til_samme_fordelingsgrunnlag() {
        var inntektsmeldingAndel = new Refusjonsandel(
            Arbeidsgiver.virksomhet("999999999"),
            InternArbeidsforholdRefDto.ref("6b7c9b3e-2f4a-4c1d-9e8f-0a1b2c3d4e5f"),
            RefusjonKilde.INNTEKTSMELDING,
            new JournalpostId("123456789"),
            List.of(
                new Refusjonsperiode(Intervall.fraOgMedTilOgMed(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31)),
                    Beløp.fra(new BigDecimal("30000.00")), RefusjonUtfall.INNVILGET, null),
                new Refusjonsperiode(Intervall.fraOgMedTilOgMed(LocalDate.of(2026, 2, 1), LocalDate.of(2026, 2, 28)),
                    Beløp.fra(new BigDecimal("0.00")), RefusjonUtfall.AVSLÅTT, RefusjonUtfallÅrsak.UTMELDT)));
        var saksbehandlerAndel = new Refusjonsandel(
            Arbeidsgiver.fra(new AktørId("1234567891234")),
            InternArbeidsforholdRefDto.nullRef(),
            RefusjonKilde.SAKSBEHANDLER,
            null,
            List.of(new Refusjonsperiode(Intervall.fraOgMedTilOgMed(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 3, 31)),
                Beløp.fra(new BigDecimal("25000.50")), RefusjonUtfall.INNVILGET, null)));
        var grunnlag = new FordelingGrunnlag(List.of(inntektsmeldingAndel, saksbehandlerAndel));

        var entitet = FordelingsgrunnlagMapperTilEntitet.map(grunnlag).build(1L);

        assertThat(FordelingsgrunnlagMapperTilFtberegning.mapGrunnlag(entitet)).isEqualTo(grunnlag);
    }
}
