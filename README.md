# hyper-async-repro

An `h/async` misses a write to its cursor dep if the write lands during the full render that first watches that dep.

On load the page types `an` into the search box. The page render sleeps for 1 second, so the action lands during the first SSE render.

## hyper main

```bash
clojure -M:main -m repro
```

Open http://localhost:3000. The box shows `an`. The results show `results for: ""` with all five fruits.

```
fetch for q = ""
action: q -> "an"
```

## Fix branch

```bash
clojure -M:fixed -m repro
```

The results show `results for: "an"` with banana and mango.

```
fetch for q = ""
action: q -> "an"
fetch for q = "an"
```

`clojure -M:good -m repro` runs aecb4a1, the parent of 95a0a3b, and shows the same as the fix branch.
