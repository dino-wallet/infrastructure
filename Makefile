.PHONY: up down proto test test-unit test-integration test-e2e test-smoke lint

up:
	docker compose up -d

down:
	docker compose down -v

proto:
	cd ../proto && buf generate

test: test-unit test-integration

test-unit:
	@for svc in gateway auth policy notification; do \
		echo "==> Testing $$svc..."; \
		cd services/$$svc && ./mvnw test -q && cd ../..; \
	done
	@for svc in document chat; do \
		echo "==> Testing $$svc..."; \
		cd services/$$svc && pytest tests/unit -q && cd ../..; \
	done

test-integration:
	docker compose -f docker-compose.test.yml up -d
	sleep 15
	@for svc in gateway auth policy notification; do \
		echo "==> Integration testing $$svc..."; \
		cd services/$$svc && ./mvnw verify -P integration-test -q && cd ../..; \
	done
	@for svc in document chat; do \
		echo "==> Integration testing $$svc..."; \
		cd services/$$svc && pytest tests/integration -q && cd ../..; \
	done
	docker compose -f docker-compose.test.yml down -v

test-smoke:
	pytest tests/smoke -v --base-url=$(STAGE_URL)

lint:
	@for svc in gateway auth policy notification; do \
		echo "==> Linting $$svc..."; \
		cd services/$$svc && ./mvnw checkstyle:check -q && cd ../..; \
	done
	ruff check services/document services/chat
	cd ../proto && buf lint
