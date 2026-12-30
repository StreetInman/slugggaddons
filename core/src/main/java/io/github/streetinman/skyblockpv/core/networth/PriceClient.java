package io.github.streetinman.skyblockpv.core.networth;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import io.github.streetinman.skyblockpv.core.api.ApiException;
import io.github.streetinman.skyblockpv.core.api.HypixelClient;
import io.github.streetinman.skyblockpv.core.api.TtlCache;

/**
 * Loads bazaar prices from the Hypixel API, lowest BIN prices from a public price list and
 * SkyHelper's networth price list, cached for 10 minutes so opening several profiles costs one
 * download. The lowest BIN and SkyHelper lists are optional: if one fails, the rest still work.
 */
public final class PriceClient {
	private final HttpClient http;
	private final HypixelClient hypixel;
	private final Supplier<String> lowestBinUrl;
	private final Supplier<String> networthUrl;
	private final TtlCache<String, Prices> cache = new TtlCache<>(Duration.ofMinutes(10));
	private final TtlCache<String, HypixelItems> items = new TtlCache<>(Duration.ofHours(6));

	public PriceClient(HttpClient http, HypixelClient hypixel, Supplier<String> lowestBinUrl, Supplier<String> networthUrl) {
		this.http = http;
		this.hypixel = hypixel;
		this.lowestBinUrl = lowestBinUrl;
		this.networthUrl = networthUrl;
	}

	public CompletableFuture<Prices> prices() {
		return cache.get("prices", k -> {
			CompletableFuture<java.util.Map<String, Double>> bin = list(lowestBinUrl.get(), Prices::parseLowestBin)
					.exceptionally(e -> java.util.Map.of());
			CompletableFuture<java.util.Map<String, Double>> networth = list(networthUrl.get(), Prices::parseNetworthList)
					.exceptionally(e -> java.util.Map.of());
			return hypixel.bazaar().thenApply(Prices::parseBazaar)
					.thenCombine(bin, (bz, lb) -> new Prices(bz, lb))
					.thenCombine(networth, (p, nw) -> new Prices(p.bazaar(), p.lowestBin(), nw));
		});
	}

	/** Item metadata (star costs, gem slots, categories) from Hypixel; no key needed. */
	public CompletableFuture<HypixelItems> items() {
		return items.get("items", k -> hypixel.resource("items").thenApply(HypixelItems::parse));
	}

	private CompletableFuture<java.util.Map<String, Double>> list(String url,
			java.util.function.Function<JsonObject, java.util.Map<String, Double>> parser) {
		if (url == null || url.isBlank()) return CompletableFuture.completedFuture(java.util.Map.of());
		HttpRequest request = HttpRequest.newBuilder(URI.create(url.strip()))
				.timeout(Duration.ofSeconds(20))
				.header("User-Agent", "slugggaddons")
				.GET().build();
		return http.sendAsync(request, HttpResponse.BodyHandlers.ofString()).thenApply(response -> {
			if (response.statusCode() != 200) {
				throw new ApiException(ApiException.Kind.HTTP, "Price list returned HTTP " + response.statusCode());
			}
			JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
			return parser.apply(json);
		});
	}
}
