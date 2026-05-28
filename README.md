# jsonplaceholder-exporter

Pobiera wszystkie posty z [JSONPlaceholder](https://jsonplaceholder.typicode.com/)
i zapisuje każdy do osobnego pliku `<id>.json`.

## Uruchomienie

```bash
./gradlew run
```

Posty wylądują w `./output/`.

### Argumenty (opcjonalne)

```bash
./gradlew run --args="<output_dir> <base_url>"
```

- `output_dir` — katalog docelowy (domyślnie `output`)
- `base_url` — adres API (domyślnie `https://jsonplaceholder.typicode.com/`)

## Stack

Kotlin · Ktor Client (CIO) · kotlinx.serialization
