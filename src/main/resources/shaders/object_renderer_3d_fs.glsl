#version 330 core

#define MAX_LIGHTS 16
#define LIGHT_AMBIENT 0
#define LIGHT_DIRECTIONAL 1

struct Light {
    int type;
    vec3 color;
    float intensity;
    vec3 direction;
};

in vec2 pTextureUV;
in vec3 pNormal;

uniform Light uLights[MAX_LIGHTS];
uniform int uLightCount;
uniform vec4 uColor;
uniform sampler2D uTexture;
uniform float uColorMixFactor;
uniform int uRenderMode;

out vec4 oFragColor;

vec3 calculateLight(Light light, vec3 normal) {
    switch (light.type) {
        case LIGHT_AMBIENT: {
            return light.color * light.intensity;
        }

        case LIGHT_DIRECTIONAL: {
            float diffuseFactor = max(-dot(normal, normalize(light.direction)), 0.0);
            return light.color * light.intensity * diffuseFactor;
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
    for (int i = 0; i < uLightCount; i++)
        lighting += calculateLight(uLights[i], normal);

    oFragColor = vec4(albedoColor.rgb * clamp(lighting, 0.0, 1.0), albedoColor.a);
}
