# `ConditionCoveredByFurtherCondition` false positive on `var value = map.get(key)`

Since 2026.3, IntelliJ's inspection *Condition is covered by further condition* reports the
null check in [Repro.java](src/main/java/Repro.java) as redundant:

```java
static boolean absentOr(String key, boolean flag) {
    var map = Map.of("a", "b");
    var value = map.get(key);
    return value == null || flag;   // Condition 'value == null' covered by subsequent condition 'flag'
}
```

It is not redundant. `Map.get` returns `null` for an absent key, so
`absentOr("missing", false)` is `true`, and it becomes `false` once the condition is removed.

| Qodana linter (`qodana-jvm-community`) | Build | Result |
| --- | --- | --- |
| 2026.3, via `JetBrains/qodana-action` v2026.3.1 | QDJVM-263.8362 | reports the condition |
| 2026.2.4, via `JetBrains/qodana-action` v2026.2.2 | QDJVM-262.12654 | reports nothing |

The [workflow](.github/workflows/qodana.yml) runs both on every push, and any finding fails
the job: in the latest run under [Actions](../../actions) the 2026.3 job is red and the 2026.2
job is green. `ConstantValue` runs in the same scan and does not call `value == null` always
false.

The same happens for any `var` read from a map whose value type is not-null (`Map.copyOf`,
`Collectors.toMap`, `Collectors.groupingBy`, a `Map<K, @NonNull V>`, any map in JSpecify
`@NullMarked` code), as long as the null check is not the last operand of the `||` or `&&`.
Declaring the type (`String value = map.get(key)`) makes the warning go away.
