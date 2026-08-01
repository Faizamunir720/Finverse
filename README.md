# Finverse — Paper Trading Lab (V2+)

Desktop paper-trading lab: **12-unit Vault Trail** (zero → investor), living Finn companion, pastel Y2K UI, real market mechanics underneath.

## How beginners learn (research-backed order)

Plain language first, then real terms unlock (Investopedia / Fidelity / NGPF-style scaffolding):

1. Vault / balance → **Wallet**
2. Shares = ownership (no trade yet)
3. What a market is
4. Buy & sell → **Trade**
5. Up / down before “P&L”
6. Don’t one-jar (diversify)
7. Charts → **Charts**
8. Weather a dip
9. Plans in advance → **Orders** (limit / stop-loss)
10. Watchlist
11. Options tasting
12. Concentration & risk-adjusted labels

Pink underlined words stay plain until that unit; tap Finn for the formal definition.

## Fun layer
- Warm Finn (breath + blink); stages change silhouette (shine / ring / sparkle / facet)
- Coin jar wallet: coins drop in / hop out; dull flash on a losing sell (number stays truth)
- Cosmetic coin skins from stickers (no gameplay effect)

## Run

```bash
cd F1_OOP_Project
export JAVA_HOME="/Library/Java/JavaVirtualMachines/jdk-17.jdk/Contents/Home"
export PATH="$JAVA_HOME/bin:/tmp/apache-maven-3.9.6/bin:$PATH"
mvn -q package -DskipTests
java -jar target/finverse.jar
```

Educational simulation only — not real financial advice.
