GRADLE := ./gradlew

.PHONY: bootstrap vendor check performance-check stress-check release-reproducibility fdroid-reproducibility signed-release unsigned-release sbom test lint assemble instrumented refresh-verification-metadata clean

bootstrap:
	./tools/bootstrap-gradle-wrapper.sh

vendor:
	./tools/vendor-grammalecte.sh

check:
	@set -eu; \
		tmp=$$(mktemp -d); trap 'rm -rf "$$tmp"' EXIT; \
		base=https://repo.maven.apache.org/maven2/io/github/dokar3; \
		for coord in quickjs-kt quickjs-kt-android quickjs-kt-jvm; do \
			exts='module pom'; \
			if [ "$$coord" = quickjs-kt-android ]; then exts="$$exts aar"; fi; \
			if [ "$$coord" = quickjs-kt-jvm ]; then exts="$$exts jar"; fi; \
			for ext in $$exts; do \
				name="$$coord-1.1.0.$$ext"; url="$$base/$$coord/1.1.0/$$name"; \
				curl --fail --silent --show-error --retry 3 --proto '=https' "$$url" -o "$$tmp/$$name"; \
				hash=$$(sha256sum "$$tmp/$$name" | cut -d ' ' -f 1); \
				if curl --fail --silent --retry 2 --proto '=https' "$$url.sha256" -o "$$tmp/sidecar"; then \
					published=$$(awk 'NR==1 {print tolower($$1)}' "$$tmp/sidecar"); \
					test "$$hash" = "$$published"; proof=sidecar-matched; \
				else proof=download-computed; fi; \
				printf 'QUICKJS_SHA256 %s %s %s %s\n' "$$coord" "$$name" "$$hash" "$$proof"; \
			done; \
		done; \
		python3 -c 'import pathlib,json,hashlib,sys; p=pathlib.Path(sys.argv[1]); [(print("QUICKJS_MODULE", v.get("name"), v.get("dependencies", []), f["name"], f["url"], f["sha256"]), (_ for _ in ()).throw(ValueError("Artifact digest mismatch")) if hashlib.sha256((p/f["url"]).read_bytes()).hexdigest()!=f["sha256"] else None) for m in p.glob("*.module") for v in json.loads(m.read_text()).get("variants", []) for f in v.get("files", []) if (p/f["url"]).is_file()]' "$$tmp"
	./tools/check-android-package-id.sh
	./tools/check-no-network-permission.sh
	shellcheck tools/*.sh
	./tools/run-actionlint.sh
	node tools/check-fdroid-metadata.mjs
	node tools/test-js-bridge.mjs
	python3 -m unittest discover -s tools -p 'test_instrumentation_results.py' -v
	$(GRADLE) --no-daemon ktlintCheck :core:test :engine-grammalecte:test :spellchecker:test :app:lintDebug

performance-check:
	$(GRADLE) --no-daemon \
		:engine-grammalecte:testDebugUnitTest \
		--tests '*EnginePerformanceRegressionTest*' \
		-PgrammalectePerf=1 \
		--rerun-tasks

stress-check:
	$(GRADLE) --no-daemon \
		:engine-grammalecte:testDebugUnitTest \
		--tests '*EngineRuntimeStressTest*' \
		-PgrammalecteStress=1 \
		--rerun-tasks

release-reproducibility:
	./tools/check-release-reproducibility.sh

fdroid-reproducibility:
	./tools/check-fdroid-reproducibility.sh

unsigned-release:
	$(GRADLE) --no-daemon :app:assembleRelease
	test -s app/build/outputs/apk/release/app-release-unsigned.apk
	./tools/check-apk-permissions.sh app/build/outputs/apk/release/app-release-unsigned.apk

signed-release:
	$(GRADLE) :app:assembleRelease \
		--no-daemon \
		--no-build-cache \
		--no-configuration-cache
	./tools/check-apk-permissions.sh app/build/outputs/apk/release/app-release-unsigned.apk
	./tools/sign-release-apk.sh
	./tools/check-apk-permissions.sh app/build/outputs/apk/release/app-release-signed.apk

sbom:
	$(GRADLE) --no-daemon cyclonedxBom
	node tools/enrich-sbom.mjs
	node tools/check-sbom.mjs

test:
	$(GRADLE) --no-daemon :core:test :engine-grammalecte:test :spellchecker:test

lint:
	$(GRADLE) --no-daemon ktlintCheck :app:lintDebug

assemble:
	$(GRADLE) --no-daemon :app:assembleDebug
	./tools/check-apk-permissions.sh app/build/outputs/apk/debug/app-debug.apk

instrumented:
	python3 tools/instrumentation_results.py preflight
	python3 tools/instrumentation_results.py prepare spellchecker
	$(GRADLE) --no-daemon --no-parallel :spellchecker:connectedDebugAndroidTest
	python3 tools/instrumentation_results.py verify spellchecker
	python3 tools/instrumentation_results.py prepare app
	$(GRADLE) --no-daemon --no-parallel :app:connectedDevAndroidTest
	python3 tools/instrumentation_results.py verify app

refresh-verification-metadata:
	$(GRADLE) --no-daemon --refresh-dependencies --write-verification-metadata sha256 \
		ktlintCheck \
		:core:test \
		:engine-grammalecte:test \
		:spellchecker:test \
		:app:lintDebug \
		:app:assembleDebug \
		:spellchecker:assembleDebugAndroidTest \
		:app:assembleDevAndroidTest \
		cyclonedxBom

clean:
	$(GRADLE) --no-daemon clean
