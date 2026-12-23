package ai.epic.creatures;

import ai.epic.core.api.ApiVersion;
import ai.epic.core.api.actor.ActorKind;
import java.util.List;

/**
 * Which kinds of creature EpicAI-Core serves to this plugin as actors, and what that means for the
 * mobs on the server. The startup line of the Paper bootstrap
 * ({@code ai.epic.creatures.paper.EpicAiCreaturesPlugin}) and the AI tool {@code status}
 * ({@code ai.epic.creatures.tools.CreaturesTools}) both say it from here.
 *
 * <p>This is a statement about Core's API as of {@link #CHECKED_API}, not a live read: Core
 * offers no list of the kinds it serves. Whoever builds this plugin against a Core that adds a
 * creature kind updates {@link #SERVED}, {@link #MEANING} and {@link #CHECKED_API} together.
 * Constants only.</p>
 */
public final class CreatureKinds {
    /** The Core API version whose actor kinds were last looked through: only {@link ActorKind#MANNEQUIN}. */
    public static final ApiVersion CHECKED_API = new ApiVersion(3, 53);

    /** The creature kinds Core serves: none so far. A mannequin is no creature. */
    public static final List<ActorKind> SERVED = List.of();

    /** What follows from {@link #SERVED} for the server's mobs. */
    public static final String MEANING = "no creature actor kind is served yet, so every mob keeps its vanilla AI";

    private CreatureKinds() {
    }
}
