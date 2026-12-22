# ShopCalc (csc418-final-095)

CSC418 Final Lab. Student: FA23-BSE-095, so N = 95.

| Parameter | Rule | Value |
|---|---|---|
| Application port | 8000 + 95 | 8095 |
| Score formula | K = (95 mod 9) + 2 = 7, C = 95 mod 13 = 4 | score(x) = x * 7 + 4 |
| HighCPU threshold | 60 + 5 * (95 mod 4) | 75% |
| Scrape interval | 95 mod 3 = 2 | 20s |
| Image and container | shopcalc-N | shopcalc-95 |

- `src/` Java application and JUnit tests
- `Dockerfile` Java 17 runtime image
- `.github/workflows/ci.yml` tests, then an amd64 + arm64 image build
- `Jenkinsfile` build, test, package, image, approval, deploy, smoke test
- `ansible/` node_exporter, Prometheus and alert rules: `cd ansible && ansible-playbook playbook.yml`
