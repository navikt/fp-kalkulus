package no.nav.foreldrepenger.kalkulus.kontrakt.request;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import no.nav.folketrygdloven.kalkulus.kodeverk.BeregningSteg;
import no.nav.folketrygdloven.kalkulus.kodeverk.FagsakYtelseType;
import no.nav.foreldrepenger.kalkulus.kontrakt.request.input.KalkulatorInputDto;
import no.nav.foreldrepenger.kalkulus.kontrakt.typer.PersonIdent;
import no.nav.foreldrepenger.kalkulus.kontrakt.typer.Saksnummer;

/**
 * Spesifikasjon for å simulere refusjon for input.
 * Krever at det allerede finnes ett beregningsgrunnlag for aktuell behandling.
 */
public record EnkelSimulerRefusjonRequestDto(@Valid @NotNull Saksnummer saksnummer,
                                             @Valid @NotNull UUID behandlingUuid,
                                             @Valid @NotNull KalkulatorInputDto kalkulatorInput) {}
