.PHONY: setup start stop ready seed-demo test build test-security test-e2e benchmark demo
setup:
	bash scripts/setup.sh
start: setup
	docker compose up --build -d
stop:
	docker compose down
ready:
	bash scripts/ready.sh
seed-demo: ready
	docker compose exec -T mongo mongosh --quiet consenthub < database/mongodb/indexes.js
test:
	cd backend && mvn test
build:
	cd frontend && npm ci && npm run build
test-security:
	cd backend && mvn -Dtest=ConsentApiSecurityTest,AuthorizationTransactionTest,AtomicUsageCounterTest,ConsentApprovalIntegrationTest test
test-e2e: ready
	bash -c 'set -a; source .env; set +a; cd frontend && npm exec playwright test'
benchmark: ready
	bash -c 'set -a; source .env; set +a; cd frontend && npm exec playwright test -g "one of 100"'
demo: start ready
	@echo "Open http://localhost:5173 and follow docs/DEMO.md"
