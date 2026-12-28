pipeline {
	options {
		timeout(time: 60, unit: 'MINUTES')
		buildDiscarder(logRotator(numToKeepStr:'20', artifactNumToKeepStr: 'main'.equals(env.BRANCH_NAME) ? '5' : '2' ))
		disableConcurrentBuilds(abortPrevious: true)
		timestamps()
	}
	agent {
		label 'ubuntu-latest'
	}
	tools {
		maven 'apache-maven-3.9.9'
		jdk 'temurin-jdk17-latest'
	}
	stages {
		stage('Import signing key') {
			// Henshin's PGP key, used by the eclipse-sign profile in p2updatesite/pom.xml.
			// Only for builds that are published: pull requests must not get access to it.
			when {
				anyOf {
					branch 'master'
					buildingTag()
				}
			}
			steps {
				withCredentials([file(credentialsId: 'secret-subkeys.asc', variable: 'KEYRING')]) {
					sh 'gpg --batch --import "${KEYRING}"'
					sh '''
						for fpr in $(gpg --list-keys --with-colons | awk -F: '/fpr:/ {print $10}' | sort -u); do
							printf '5\\ny\\n' | gpg --batch --command-fd 0 --expert --edit-key "$fpr" trust
						done
					'''
				}
			}
		}
		stage('Build') {
			steps {
				script {
					def build = '''
						mvn clean verify -P $PROFILES --fail-at-end -Dmaven.test.failure.ignore=true \
							--batch-mode --no-transfer-progress --threads 1C
					'''
					if (env.BRANCH_NAME == 'master' || env.TAG_NAME) {
						// Published builds are signed: the jars with the Eclipse Foundation certificate (eclipse-sign
						// profile in pom.xml) and the rest of the update site with Henshin's PGP key (p2updatesite/pom.xml)
						withCredentials([string(credentialsId: 'gpg-passphrase', variable: 'MAVEN_GPG_PASSPHRASE')]) {
							withEnv(['PROFILES=strict-jdk,javadoc,eclipse-sign']) {
								sh build
							}
						}
					} else {
						withEnv(['PROFILES=strict-jdk,javadoc']) {
							sh build
						}
					}
				}
			}
			post {
				always {
					archiveArtifacts artifacts: '.*log,**/target/**/.*log', allowEmptyArchive: true
					junit allowEmptyResults: true, testResults: '**/target/surefire-reports/*.xml'
					discoverGitReferenceBuild referenceJob: 'eclipse.henshin/master'
					recordIssues enabledForFailure: true, publishAllIssues: true, ignoreQualityGate: true, tools: [
							eclipse(name: 'Compiler', pattern: '**/target/compilelogs/*.xml'),
							javaDoc()
						], qualityGates: [[threshold: 1, type: 'NEW', unstable: true]]
					recordIssues enabledForFailure: true, publishAllIssues: true, ignoreQualityGate: true, tools: [
							mavenConsole(),
						], qualityGates: [[threshold: 1, type: 'NEW_HIGH', unstable: true]]
				}
			}
		}
		stage('Deploy') {
			when {
				branch 'master'
			}
			steps{
				sshagent(['projects-storage.eclipse.org-bot-ssh']) {
					sh '''
						BUILD=nightly
						SRC="p2updatesite/target/repository"
						TRG="/home/data/httpd/download.eclipse.org/modeling/emft/henshin/updates/$BUILD"

						ssh genie.henshin@projects-storage.eclipse.org "rm -rf $TRG && mkdir -p $TRG"

						scp -r $SRC/* genie.henshin@projects-storage.eclipse.org:$TRG
						ssh genie.henshin@projects-storage.eclipse.org ls -al $TRG
					'''
				}
			}
		}
	}
}
