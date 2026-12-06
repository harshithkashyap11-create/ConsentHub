.PHONY: start stop test build
start:
	docker compose up --build -d
stop:
	docker compose down
test:
	cd backend && mvn test
build:
	cd frontend && npm ci && npm run build
