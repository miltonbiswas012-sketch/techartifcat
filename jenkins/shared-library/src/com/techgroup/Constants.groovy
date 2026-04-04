// Jenkins Shared Library Configuration
// Location: src/com/techgroup/Constants.groovy

package com.techgroup

class Constants {
    static final String APP_NAME = 'techartifcat'
    static final String DOCKER_REGISTRY = 'docker.io'

    static final Map ENVIRONMENTS = [
        'dev': [
            'namespace': 'dev',
            'replicas': '2',
            'cpuRequest': '250m',
            'cpuLimit': '500m',
            'memoryRequest': '256Mi',
            'memoryLimit': '512Mi',
            'imagePullPolicy': 'Always'
        ],
        'it': [
            'namespace': 'it',
            'replicas': '3',
            'cpuRequest': '500m',
            'cpuLimit': '1000m',
            'memoryRequest': '512Mi',
            'memoryLimit': '1024Mi',
            'imagePullPolicy': 'Always'
        ],
        'production': [
            'namespace': 'production',
            'replicas': '5',
            'cpuRequest': '1000m',
            'cpuLimit': '2000m',
            'memoryRequest': '1024Mi',
            'memoryLimit': '2048Mi',
            'imagePullPolicy': 'IfNotPresent'
        ]
    ]
}

