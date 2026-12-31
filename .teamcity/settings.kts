import jetbrains.buildServer.configs.kotlin.*
import jetbrains.buildServer.configs.kotlin.buildSteps.maven
import jetbrains.buildServer.configs.kotlin.triggers.vcs
import jetbrains.buildServer.configs.kotlin.vcs.GitVcsRoot

version = "2025.07"

project {
    vcsRoot(Fork)
    buildType(Plaindoll)
}

object Fork : GitVcsRoot({
    id("HttpsGithubComBrg171171exampleTeamcityGitRefsHeadsMaster")
    name = "https://github.com/brg171171/example-teamcity.git#refs/heads/master"
    url = "https://github.com/brg171171/example-teamcity.git"
    branch = "refs/heads/master"
    branchSpec = "+:refs/heads/*"
})

object Plaindoll : BuildType({
    id("Build")
    name = "Build"
    artifactRules = "target/plaindoll-*.jar => artifacts"
    vcs { root(Fork) }
    steps {
        maven {
            name = "Master: clean deploy"
            conditions { equals("teamcity.build.branch.is_default", "true") }
            goals = "clean deploy"
            userSettingsSelection = "settings.xml"
        }
        maven {
            name = "Other branches: clean test"
            conditions { equals("teamcity.build.branch.is_default", "false") }
            goals = "clean test"
        }
    }
    triggers { vcs { branchFilter = "+:*" } }
})
