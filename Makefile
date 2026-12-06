.PHONY: start stop test build setup
setup:
	bash scripts/setup.sh

start: setup
	docker compose up --build -d
stop:
	docker compose down
test:
	cd backend && mvn test
build:
	cd frontend && npm ci && npm run build
