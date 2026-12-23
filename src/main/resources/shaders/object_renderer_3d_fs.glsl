#version 330 core

#define MAX_LIGHTS 16
#define LIGHT_AMBIENT 0
#define LIGHT_DIRECTIONAL 1
#define LIGHT_POINT 2
#define LIGHT_SPOT 3

struct Light {
    int type;
    vec3 color;
    float intensity;
    vec3 direction;
    vec3 position;
    float range;
    float innerCutoff;
    float outerCutoff;
};

in vec2 pTextureUV;
in vec3 pNormal;
in vec3 pWorldPosition;

uniform Light uLights[MAX_LIGHTS];
uniform int uLightCount;
uniform vec4 uColor;
uniform sampler2D uTexture;
uniform float uColorMixFactor;
uniform int uRenderMode;

out vec4 oFragColor;

float calculateAttenuation(float distanceToLight, float range) {
    if (range <= 0.0 || distanceToLight >= range)
        return 0.0;

    float attenuation = 1.0 - distanceToLight / range;
    return attenuation * attenuation;
}

vec3 calculateLight(Light light, vec3 normal, vec3 worldPosition) {
    switch (light.type) {
        case LIGHT_AMBIENT: {
            return light.color * light.intensity;
        }

        case LIGHT_DIRECTIONAL: {
            float diffuseFactor = max(-dot(normal, normalize(light.direction)), 0.0);
            return light.color * light.intensity * diffuseFactor;
        }

        case LIGHT_POINT:
        case LIGHT_SPOT: {
            vec3 lightOffset = light.position - worldPosition;
            float distanceToLight = length(lightOffset);
            float attenuation = calculateAttenuation(distanceToLight, light.range);
            if (attenuation <= 0.0 || distanceToLight <= 0.00001)
                return vec3(0.0);

            vec3 lightDirection = lightOffset / distanceToLight;
            float diffuseFactor = max(dot(normal, lightDirection), 0.0);
            float coneFactor = 1.0;

            if (light.type == LIGHT_SPOT) {
                if (dot(light.direction, light.direction) == 0.0)
                    return vec3(0.0);

                float theta = dot(-lightDirection, normalize(light.direction));
                // Very close angles can produce identical floating-point cutoff values.
                if (light.innerCutoff == light.outerCutoff)
                    coneFactor = step(light.outerCutoff, theta);
                else
                    coneFactor = smoothstep(light.outerCutoff, light.innerCutoff, theta);
            }

            return light.color * light.intensity * diffuseFactor * attenuation * coneFactor;
        }
    }

    return vec3(0.0);
}

void main() {
    vec4 albedoColor = vec4(0.0, 0.0, 0.0, 1.0);
    switch (uRenderMode) {
        case 0: // COLORED
            albedoColor = uColor;
            break;

        case 1: // TEXTURED
            albedoColor = texture(uTexture, pTextureUV);
            break;

        case 2: // MIXED
            vec4 texColor = texture(uTexture, pTextureUV);
            albedoColor = (1.0 - uColorMixFactor) * texColor + uColorMixFactor * uColor;
            break;
    }

    vec3 lighting = vec3(0.0, 0.0, 0.0);
    vec3 normal = normalize(pNormal);
    for (int index = 0; index < uLightCount; index++)
        lighting += calculateLight(uLights[index], normal, pWorldPosition);

    oFragColor = vec4(albedoColor.rgb * clamp(lighting, 0.0, 1.0), albedoColor.a);
}
