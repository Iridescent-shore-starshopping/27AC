# Click Variance

An autoclicker clicks with a rhythm that is too regular for a person.

```mermaid
flowchart LR
  A[60 clicks in a row] --> B[Measure the ticks<br/>between them]
  B --> C{Almost no variation?}
  C -- Yes --> F[Flag]
  C -- No --> P[Pass]
```

**v0:** flags only a perfectly even rhythm.

## Known issues

- **Random delays pass.** Most autoclickers add random delays on purpose. Comparing the shape of the delays belongs in the open click-distribution check.
- **Uneven speeds pass.** Time is measured in ticks of 50 ms. An autoclicker at 12 clicks per second alternates between 1 and 2 ticks, which looks like variation.
- **We need recordings of real clicking.** The limit is a guess. Honest recordings of fast clicking would show how low real variation gets.

Settings are in `config.yml` under `checks.click-variance`.
